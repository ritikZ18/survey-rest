const output = document.getElementById("console-output");
const outputStatus = document.getElementById("output-status");
const baseDisplay = document.getElementById("base-url-display");
const baseInput = document.getElementById("api-base");
const statusPill = document.getElementById("api-status");
const statusText = statusPill?.querySelector(".status-text");

const surveyList = document.getElementById("survey-list");
const itemList = document.getElementById("item-list");
const instanceList = document.getElementById("instance-list");
const surveyStateList = document.getElementById("survey-state-list");
const instanceStateList = document.getElementById("instance-state-list");

const statsItems = document.getElementById("stat-items");
const statsSurveys = document.getElementById("stat-surveys");
const statsInstances = document.getElementById("stat-instances");
const statsItemInstances = document.getElementById("stat-item-instances");

const tabButtons = document.querySelectorAll(".tab-btn");
const tabPanels = document.querySelectorAll("[data-tab-panel]");
const themeDropdown = document.getElementById("theme-dropdown");
const themeButton = document.getElementById("theme-button");
const themeMenu = document.getElementById("theme-menu");
const themeOptions = document.querySelectorAll(".theme-option");
const uiModeLabel = document.getElementById("ui-mode-label");

let baseUrl = "/api";

const setActiveTab = (tabName) => {
  tabButtons.forEach((button) => {
    button.classList.toggle("active", button.dataset.tab === tabName);
  });
  tabPanels.forEach((panel) => {
    panel.classList.toggle("active", panel.dataset.tabPanel === tabName);
  });
};

const escapeHtml = (value) =>
  value
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/\"/g, "&quot;")
    .replace(/'/g, "&#39;");

const renderOutput = (payload, statusTextLabel, ok) => {
  if (!output || !outputStatus) {
    return;
  }
  const label = statusTextLabel || "Done";
  outputStatus.textContent = label;
  outputStatus.classList.remove("status-ok", "status-bad", "status-warn");
  outputStatus.classList.add(ok ? "status-ok" : "status-bad");
  const prompt = `surveystream@console:~$ ${label.toLowerCase()}`;
  const json = JSON.stringify(payload, null, 2);
  output.innerHTML = `<span class="prompt-line">${escapeHtml(prompt)}</span>${escapeHtml(json)}`;
};

const normalizeBase = (value) => {
  if (!value) {
    return "/api";
  }
  return value.replace(/\/+$/, "");
};

const toUrl = (path) => {
  const normalized = normalizeBase(baseUrl);
  if (!path) {
    return normalized;
  }
  return `${normalized}${path.startsWith("/") ? path : `/${path}`}`;
};

const setOutput = (payload, statusText) => {
  renderOutput(payload, statusText, true);
};

const setError = (payload, statusText) => {
  renderOutput(payload, statusText || "Error", false);
};

const fetchJson = async (path, options = {}) => {
  const response = await fetch(toUrl(path), options);
  const text = await response.text();
  const data = text ? JSON.parse(text) : {};
  return { ok: response.ok, status: response.status, data };
};

const renderList = (container, items, titleKey, subtitleKey) => {
  if (!container) {
    return;
  }
  container.innerHTML = "";
  if (!items || items.length === 0) {
    container.textContent = "No data yet.";
    return;
  }
  items.forEach((item) => {
    const wrapper = document.createElement("div");
    wrapper.className = "data-item";
    const title = document.createElement("strong");
    title.textContent = item[titleKey] || item.id;
    const subtitle = document.createElement("span");
    subtitle.textContent = `${subtitleKey}: ${item[subtitleKey] || "-"}`;
    const idLine = document.createElement("span");
    idLine.className = "data-id";
    idLine.textContent = `id: ${item.id || "-"}`;
    wrapper.appendChild(title);
    wrapper.appendChild(subtitle);
    wrapper.appendChild(idLine);
    container.appendChild(wrapper);
  });
};

const renderStateList = (container, states) => {
  container.innerHTML = "";
  if (!states) {
    container.textContent = "No data yet.";
    return;
  }
  Object.entries(states).forEach(([key, value]) => {
    const pill = document.createElement("div");
    pill.className = "state-pill";
    pill.textContent = `${key}: ${value}`;
    container.appendChild(pill);
  });
};

const refreshStats = async () => {
  try {
    const result = await fetchJson("/stats");
    if (!result.ok) {
      throw new Error(`Stats failed with ${result.status}`);
    }
    statsItems.textContent = result.data.surveyItems ?? "--";
    statsSurveys.textContent = result.data.surveys ?? "--";
    statsInstances.textContent = result.data.surveyInstances ?? "--";
    statsItemInstances.textContent = result.data.surveyItemInstances ?? "--";
    renderStateList(surveyStateList, result.data.surveyStates);
    renderStateList(instanceStateList, result.data.instanceStates);
  } catch (error) {
    statsItems.textContent = "--";
    statsSurveys.textContent = "--";
    statsInstances.textContent = "--";
    statsItemInstances.textContent = "--";
    surveyStateList.textContent = "Stats unavailable";
    instanceStateList.textContent = "Stats unavailable";
  }
};

const refreshSurveys = async () => {
  const result = await fetchJson("/surveys");
  if (result.ok) {
    renderList(surveyList, result.data.surveys, "name", "state");
  } else {
    surveyList.textContent = "Unable to load surveys.";
  }
};

const refreshItems = async () => {
  const result = await fetchJson("/survey-items");
  if (result.ok) {
    renderList(itemList, result.data.items, "questionStem", "id");
  } else {
    itemList.textContent = "Unable to load items.";
  }
};

const refreshInstances = async () => {
  if (!instanceList) {
    return;
  }
  const result = await fetchJson("/survey-instances");
  if (result.ok) {
    renderList(instanceList, result.data.instances, "userName", "state");
  } else {
    instanceList.textContent = "Unable to load instances.";
  }
};

const refreshAll = async () => {
  baseUrl = normalizeBase(baseInput.value);
  baseDisplay.textContent = baseUrl;
  try {
    const result = await fetchJson("");
    statusPill.classList.remove("status-bad", "status-warn");
    statusPill.classList.add("status-ok");
    if (statusText) {
      statusText.textContent = result.data.message || "Survey API is running";
    } else {
      statusPill.textContent = result.data.message || "Survey API is running";
    }
  } catch (error) {
    statusPill.classList.remove("status-ok", "status-warn");
    statusPill.classList.add("status-bad");
    if (statusText) {
      statusText.textContent = "Survey API is stopped";
    } else {
      statusPill.textContent = "Survey API is stopped";
    }
  }
  await Promise.all([refreshStats(), refreshSurveys(), refreshItems(), refreshInstances()]);
};

document.getElementById("refresh-data").addEventListener("click", refreshAll);
baseInput.addEventListener("change", refreshAll);

tabButtons.forEach((button) => {
  button.addEventListener("click", () => {
    setActiveTab(button.dataset.tab);
  });
});

const applyTheme = (value) => {
  const theme = value || "kubuntu";
  document.body.dataset.theme = theme;
  if (uiModeLabel) {
    uiModeLabel.textContent = theme.toUpperCase();
  }
  try {
    window.localStorage.setItem("survey-ui-theme", theme);
  } catch (error) {
    // ignore storage failures
  }
};

const storedTheme = (() => {
  try {
    return window.localStorage.getItem("survey-ui-theme");
  } catch (error) {
    return null;
  }
})();

applyTheme(storedTheme || "kubuntu");

if (themeButton && themeDropdown) {
  themeButton.addEventListener("click", () => {
    themeDropdown.classList.toggle("open");
  });
}

themeOptions.forEach((option) => {
  option.addEventListener("click", () => {
    applyTheme(option.dataset.theme);
    themeDropdown?.classList.remove("open");
  });
});

document.addEventListener("click", (event) => {
  if (!themeDropdown) {
    return;
  }
  if (!themeDropdown.contains(event.target)) {
    themeDropdown.classList.remove("open");
  }
});

document.getElementById("form-item").addEventListener("submit", async (event) => {
  event.preventDefault();
  const questionStem = document.getElementById("question-stem").value.trim();
  const answersRaw = document.getElementById("possible-answers").value;
  const correctAnswer = Number.parseInt(document.getElementById("correct-answer").value, 10);

  const possibleAnswers = answersRaw
    .split(",")
    .map((answer) => answer.trim())
    .filter((answer) => answer.length > 0);

  const payload = { questionStem, possibleAnswers, correctAnswer };
  const result = await fetchJson("/survey-items", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (result.ok) {
    setOutput(result.data, "Survey item created");
    await refreshItems();
    await refreshStats();
  } else {
    setError(result.data || { error: "Create failed" }, "Create failed");
  }
});

document.getElementById("form-survey").addEventListener("submit", async (event) => {
  event.preventDefault();
  const name = document.getElementById("survey-name").value.trim();
  const payload = { name };

  const result = await fetchJson("/surveys", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (result.ok) {
    setOutput(result.data, "Survey created");
    await refreshSurveys();
    await refreshStats();
  } else {
    setError(result.data || { error: "Create failed" }, "Create failed");
  }
});

document.getElementById("form-instance").addEventListener("submit", async (event) => {
  event.preventDefault();
  const surveyId = document.getElementById("instance-survey-id").value.trim();
  const userName = document.getElementById("instance-user").value.trim();
  const payload = { surveyId, userName };

  const result = await fetchJson("/survey-instances", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (result.ok) {
    setOutput(result.data, "Instance created");
    await refreshInstances();
    await refreshStats();
  } else {
    setError(result.data || { error: "Create failed" }, "Create failed");
  }
});

document.getElementById("form-link-item").addEventListener("submit", async (event) => {
  event.preventDefault();
  const surveyId = document.getElementById("link-survey-id").value.trim();
  const itemId = document.getElementById("link-item-id").value.trim();
  const result = await fetchJson(`/surveys/${surveyId}/items/${itemId}`, {
    method: "PUT",
  });

  if (result.ok) {
    setOutput(result.data, "Item linked");
    await refreshSurveys();
  } else {
    setError(result.data || { error: "Link failed" }, "Link failed");
  }
});

document.getElementById("form-complete").addEventListener("submit", async (event) => {
  event.preventDefault();
  const surveyId = document.getElementById("complete-survey-id").value.trim();
  const result = await fetchJson(`/surveys/${surveyId}/complete`, {
    method: "PUT",
  });

  if (result.ok) {
    setOutput(result.data, "Survey completed");
    await refreshSurveys();
    await refreshStats();
  } else {
    setError(result.data || { error: "Complete failed" }, "Complete failed");
  }
});

document.getElementById("form-answer").addEventListener("submit", async (event) => {
  event.preventDefault();
  const instanceId = document.getElementById("answer-instance-id").value.trim();
  const itemInstanceId = document.getElementById("answer-item-id").value.trim();
  const answerChoice = Number.parseInt(document.getElementById("answer-choice").value, 10);
  const payload = { answerChoice };

  const result = await fetchJson(`/survey-instances/${instanceId}/items/${itemInstanceId}/answer`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (result.ok) {
    setOutput(result.data, "Answer submitted");
    await refreshStats();
  } else {
    setError(result.data || { error: "Answer failed" }, "Answer failed");
  }
});

document.getElementById("form-delete-survey").addEventListener("submit", async (event) => {
  event.preventDefault();
  const surveyId = document.getElementById("delete-survey-id").value.trim();
  const result = await fetchJson(`/surveys/${surveyId}`, {
    method: "DELETE",
  });

  if (result.ok) {
    setOutput(result.data, "Survey deleted");
    await refreshSurveys();
    await refreshStats();
  } else {
    setError(result.data || { error: "Delete failed" }, "Delete failed");
  }
});

const defaultTab = document.querySelector(".tab-btn.active")?.dataset.tab || tabButtons[0]?.dataset.tab;
if (defaultTab) {
  setActiveTab(defaultTab);
}

renderOutput(
  { message: "Console ready. Use the forms to create items, surveys, and instances." },
  "Ready",
  true
);

refreshAll();
