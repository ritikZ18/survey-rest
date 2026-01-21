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
