# Deployment Guide

This service is ready for container-based deployment. Use the Dockerfile in the repo
for local runs or IBM Cloud Code Engine.

## Local Docker

```bash
docker build -t survey-rest:latest .
docker run --rm -p 8080:8080 survey-rest:latest
```

Then open:
- UI: http://localhost:8080/
- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

## Docker Compose (Postgres + App)

Run the full V2 stack (Postgres + app) using docker compose:

```bash
docker compose up --build
```

Then open:
- UI: http://localhost:8080/
- V2 API: http://localhost:8080/api/v2

Stop and remove containers:

```bash
docker compose down
```

## IBM Cloud Code Engine (container image)

1. Log in and target your resource group:

```bash
ibmcloud login
ibmcloud target -g <resource-group>
```

2. Log in to IBM Cloud Container Registry and create a namespace:

```bash
ibmcloud cr login
ibmcloud cr namespace-add survey
```

3. Build and push the image:

```bash
docker build -t survey-rest:latest .
docker tag survey-rest:latest <region>.icr.io/survey/survey-rest:latest
docker push <region>.icr.io/survey/survey-rest:latest
```

4. Create a Code Engine project and application:

```bash
ibmcloud ce project create --name survey-rest
ibmcloud ce project select --name survey-rest
ibmcloud ce app create --name survey-rest \
  --image <region>.icr.io/survey/survey-rest:latest \
  --port 8080 \
  --min-scale 1 \
  --max-scale 5
```

5. Get the application URL:

```bash
ibmcloud ce app get --name survey-rest
```

Use the URL in the UI dashboard by updating the "API Base URL" field.

## Free hosting options (Render + Netlify)

If you need a free deployment option, Render is currently the best fit for the backend.
Fly.io no longer offers a free tier (credits only).

### Provider choice (free)

- **Render**: has a **Free** web service and **Free Postgres**, but with limits
  (web service sleeps after 15 minutes idle; free Postgres expires after 30 days). [Render Free](https://render.com/docs/free)
- **Fly.io**: **no free tier** (trial/credits and usage-based billing). [Fly Costs](https://fly.io/docs/about/cost-management/)

If your UI is a separate Vite/React build, use **Netlify** for the frontend. Otherwise,
the UI already ships with the backend and you can deploy a single service.

---

# A) Backend (Spring Boot + Postgres) on Render (free)

## 0) Make Spring Boot bind to Render's `PORT`

Render injects the port in the `PORT` environment variable (default 10000 if not set).
This repo already supports `server.port=${PORT:8080}` in `application.properties`.

## 1) Create the Postgres database (Render)

1. Render Dashboard -> **New** -> **PostgreSQL**
2. Choose **Free**
3. Copy the DB connection values.

Note: Render Free Postgres has **1 GB**, **no backups**, and **expires after 30 days**. [Render Free](https://render.com/docs/free)

## 2) Create the Web Service (Render) from your repo/Dockerfile

1. Render Dashboard -> **New** -> **Web Service**
2. Connect GitHub repo
3. Choose **Docker** (Render builds from your `Dockerfile`). [Render Docker](https://render.com/docs/docker)
4. Plan: **Free**

## 3) Set environment variables on the Render Web Service

Set these (Render -> Service -> **Environment**):

- `SPRING_PROFILES_ACTIVE=v2`
- `DB_URL=jdbc:postgresql://<host>:<port>/<db>`
- `DB_USER=...`
- `DB_PASSWORD=...`
- `JWT_SECRET=...`

Render also sets `PORT` automatically. Spring will read it via `server.port`.
[Render env vars](https://render.com/docs/environment-variables)

## 4) Deploy

Render builds and deploys on each git push. [Render Web Services](https://render.com/docs/web-services)

Your backend URL will look like:

- `https://<service>.onrender.com`
- API: `https://<service>.onrender.com/api`
- V2 API: `https://<service>.onrender.com/api/v2`

## 5) Render free sleep behavior

Free web services spin down after 15 minutes of no inbound traffic. The first request
after idle can be slow. [Render Free](https://render.com/docs/free)

---

# B) UI on Netlify (Vite/React)

If the UI is bundled inside the Spring Boot app (served at `/`), you do not need Netlify.
Netlify only makes sense if you have a separate frontend build (Vite `dist/`).

## 1) Deploy to Netlify

1. Netlify -> **Add new site** -> **Import from Git**
2. Build command: `npm run build`
3. Publish directory: `dist`

Netlify Vite guide: [Netlify Vite](https://docs.netlify.com/build/frameworks/framework-setup-guides/vite/)

## 2) Set API URL in the UI

If your UI uses an env var, set it in Netlify:

- `VITE_API_BASE_URL=https://<service>.onrender.com/api`

Vite only exposes env vars prefixed with `VITE_` to the browser.
[Vite env docs](https://vite.dev/guide/env-and-mode)

If your UI uses the "API Base URL" field in the dashboard, paste the deployed API URL there.

## 3) SPA routing redirect (React Router)

Add `public/_redirects`:

```
/*  /index.html  200
```

---

# C) CORS (UI and API on different domains)

If UI is on Netlify and API is on Render, enable CORS for your Netlify site origin
(and allow `Authorization` for JWT).

Example Spring config:

```java
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**")
      .allowedOrigins("https://YOUR_SITE.netlify.app")
      .allowedMethods("GET","POST","PUT","DELETE","OPTIONS")
      .allowedHeaders("*");
  }
}
```

---

# Fly.io (if you still want it)

Fly.io deployment works with a Dockerfile (`fly launch`, `fly deploy`), but it is **not free**
for new accounts. [Fly Docker](https://fly.io/docs/languages-and-frameworks/dockerfile/)
