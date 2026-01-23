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

const v2TeacherToken = document.getElementById("v2-teacher-token");
const v2StudentToken = document.getElementById("v2-student-token");
const v2JoinCode = document.getElementById("v2-session-join-code");
const v2JoinLink = document.getElementById("v2-session-join-link");
const v2ParticipantsList = document.getElementById("v2-participants-list");
const v2StudentSession = document.getElementById("v2-student-session");
const v2BaseInput = document.getElementById("v2-base");
const toast = document.getElementById("toast");

let baseUrl = "/api";
let v2BaseUrl = "/api/v2";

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
  showToast(ok ? `${label} ✓` : `${label} ✕`);
};

const copyToClipboard = async (value) => {
  if (!value) {
    return;
  }
  try {
    await navigator.clipboard.writeText(value);
    showToast("Copied to clipboard");
  } catch (error) {
    const textArea = document.createElement("textarea");
    textArea.value = value;
    document.body.appendChild(textArea);
    textArea.select();
    document.execCommand("copy");
    document.body.removeChild(textArea);
    showToast("Copied to clipboard");
  }
};

const downloadJson = (filename, data) => {
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
};

const getStoredToken = (key) => {
  try {
    return window.localStorage.getItem(key);
  } catch (error) {
    return null;
  }
};

const setStoredValue = (key, value) => {
  try {
    window.localStorage.setItem(key, value);
  } catch (error) {
    // ignore storage failures
  }
};

const setStoredToken = (key, value) => {
  try {
    window.localStorage.setItem(key, value);
  } catch (error) {
    // ignore storage failures
  }
};

const setTokenDisplay = (element, token) => {
  if (!element) {
    return;
  }
  element.textContent = token || "not set";
};

const getV2Origin = () => {
  if (v2BaseUrl.startsWith("http")) {
    try {
      return new URL(v2BaseUrl).origin;
    } catch (error) {
      return window.location.origin;
    }
  }
  return window.location.origin;
};

const showToast = (message) => {
  if (!toast) {
    return;
  }
  toast.textContent = message;
  toast.classList.remove("hidden");
  toast.classList.add("show");
  window.clearTimeout(showToast.timeoutId);
  showToast.timeoutId = window.setTimeout(() => {
    toast.classList.remove("show");
    toast.classList.add("hidden");
  }, 1500);
};

const normalizeBase = (value) => {
  if (!value) {
    return "/api";
  }
  return value.replace(/\/+$/, "");
};

const normalizeV2Base = (value) => {
  if (!value) {
    return "/api/v2";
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
  const label = statusText || "Error";
  renderOutput(payload, label, false);
};

const fetchJson = async (path, options = {}) => {
  try {
    const response = await fetch(toUrl(path), options);
    const text = await response.text();
    const data = text ? JSON.parse(text) : {};
    return { ok: response.ok, status: response.status, data };
  } catch (error) {
    return { ok: false, status: 0, data: { error: "Network error" } };
  }
};

const fetchV2 = async (path, options = {}, tokenKey) => {
  const headers = Object.assign({}, options.headers || {});
  const token = tokenKey ? getStoredToken(tokenKey) : null;
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  try {
    const response = await fetch(`${v2BaseUrl}${path}`, {
      ...options,
      headers,
    });
    const text = await response.text();
    const data = text ? JSON.parse(text) : {};
    return { ok: response.ok, status: response.status, data };
  } catch (error) {
    return { ok: false, status: 0, data: { error: "V2 API unreachable. Start server with SPRING_PROFILES_ACTIVE=v2" } };
  }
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
    const resolvedId = item.id || item.participantId || item.sessionId || item.questionId || item.surveyId;
    const wrapper = document.createElement("div");
    wrapper.className = "data-item";
    const title = document.createElement("strong");
    title.textContent = item[titleKey] || resolvedId || "item";
    const subtitle = document.createElement("span");
    const subtitleValue = typeof subtitleKey === "function" ? subtitleKey(item) : item[subtitleKey];
    subtitle.textContent = `${typeof subtitleKey === "function" ? "info" : subtitleKey}: ${subtitleValue || "-"}`;
    const idLine = document.createElement("span");
    idLine.className = "data-id";
    idLine.textContent = `id: ${resolvedId || "-"}`;
    const copyButton = document.createElement("button");
    copyButton.className = "copy-btn";
    copyButton.textContent = "Copy ID";
    copyButton.addEventListener("click", () => {
      copyToClipboard(resolvedId);
    });
    wrapper.appendChild(title);
    wrapper.appendChild(subtitle);
    wrapper.appendChild(idLine);
    wrapper.appendChild(copyButton);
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

const storedV2Base = getStoredToken("v2BaseUrl");
if (v2BaseInput) {
  v2BaseUrl = normalizeV2Base(storedV2Base || v2BaseUrl);
  v2BaseInput.value = v2BaseUrl;
  v2BaseInput.addEventListener("change", (event) => {
    const value = normalizeV2Base(event.target.value.trim());
    v2BaseUrl = value || "/api/v2";
    setStoredValue("v2BaseUrl", v2BaseUrl);
    showToast(`V2 base set to ${v2BaseUrl}`);
  });
}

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

const exportInstanceForm = document.getElementById("form-export-instance");
if (exportInstanceForm) {
  exportInstanceForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const instanceId = document.getElementById("export-instance-id").value.trim();
    const result = await fetchJson(`/survey-instances/${instanceId}`);
    if (result.ok) {
      setOutput(result.data, "Instance exported");
      downloadJson(`survey-instance-${instanceId}.json`, result.data);
    } else {
      setError(result.data || { error: "Export failed" }, "Export failed");
    }
  });
}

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

const teacherTokenKey = "v2TeacherToken";
const studentTokenKey = "v2StudentToken";

setTokenDisplay(v2TeacherToken, getStoredToken(teacherTokenKey));
setTokenDisplay(v2StudentToken, getStoredToken(studentTokenKey));

const copyTeacherTokenBtn = document.getElementById("copy-teacher-token");
if (copyTeacherTokenBtn) {
  copyTeacherTokenBtn.addEventListener("click", () => {
    copyToClipboard(getStoredToken(teacherTokenKey));
  });
}

const copyStudentTokenBtn = document.getElementById("copy-student-token");
if (copyStudentTokenBtn) {
  copyStudentTokenBtn.addEventListener("click", () => {
    copyToClipboard(getStoredToken(studentTokenKey));
  });
}

const copyJoinCodeBtn = document.getElementById("copy-join-code");
if (copyJoinCodeBtn) {
  copyJoinCodeBtn.addEventListener("click", () => {
    copyToClipboard(v2JoinCode?.textContent);
  });
}

const copyJoinLinkBtn = document.getElementById("copy-join-link");
if (copyJoinLinkBtn) {
  copyJoinLinkBtn.addEventListener("click", () => {
    copyToClipboard(v2JoinLink?.textContent);
  });
}

const v2RegisterForm = document.getElementById("form-v2-register");
if (v2RegisterForm) {
  v2RegisterForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      name: document.getElementById("v2-register-name").value.trim(),
      email: document.getElementById("v2-register-email").value.trim(),
      password: document.getElementById("v2-register-password").value,
    };
    const result = await fetchV2("/admin/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    if (result.ok) {
      setStoredToken(teacherTokenKey, result.data.token);
      setTokenDisplay(v2TeacherToken, result.data.token);
      setOutput(result.data, "Teacher registered");
    } else {
      setError(result.data || { error: "Register failed" }, "Register failed");
    }
  });
}

const v2LoginForm = document.getElementById("form-v2-login");
if (v2LoginForm) {
  v2LoginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      email: document.getElementById("v2-login-email").value.trim(),
      password: document.getElementById("v2-login-password").value,
    };
    const result = await fetchV2("/admin/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    if (result.ok) {
      setStoredToken(teacherTokenKey, result.data.token);
      setTokenDisplay(v2TeacherToken, result.data.token);
      setOutput(result.data, "Teacher logged in");
    } else {
      setError(result.data || { error: "Login failed" }, "Login failed");
    }
  });
}

const v2CreateSurveyForm = document.getElementById("form-v2-create-survey");
if (v2CreateSurveyForm) {
  v2CreateSurveyForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      title: document.getElementById("v2-survey-title").value.trim(),
      description: document.getElementById("v2-survey-description").value.trim(),
    };
    const result = await fetchV2("/surveys", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    }, teacherTokenKey);
    if (result.ok) {
      setOutput(result.data, "V2 survey created");
    } else {
      setError(result.data || { error: "Create failed" }, "Create failed");
    }
  });
}

const v2AddQuestionForm = document.getElementById("form-v2-add-question");
if (v2AddQuestionForm) {
  v2AddQuestionForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const surveyId = document.getElementById("v2-question-survey-id").value.trim();
    const answers = document.getElementById("v2-question-answers").value
      .split(",")
      .map((answer) => answer.trim())
      .filter((answer) => answer.length > 0);
    const payload = {
      questionStem: document.getElementById("v2-question-stem").value.trim(),
      possibleAnswers: answers,
      correctAnswer: Number.parseInt(document.getElementById("v2-question-correct").value, 10),
    };
    const result = await fetchV2(`/surveys/${surveyId}/questions`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    }, teacherTokenKey);
    if (result.ok) {
      setOutput(result.data, "Question added");
    } else {
      setError(result.data || { error: "Add question failed" }, "Add question failed");
    }
  });
}

const v2CreateSessionForm = document.getElementById("form-v2-create-session");
if (v2CreateSessionForm) {
  v2CreateSessionForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      surveyId: document.getElementById("v2-session-survey-id").value.trim(),
      joinPassword: document.getElementById("v2-session-password").value,
    };
    const result = await fetchV2("/sessions", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    }, teacherTokenKey);
    if (result.ok) {
      setOutput(result.data, "Session created");
      if (v2JoinCode) {
        v2JoinCode.textContent = result.data.joinCode || "not set";
      }
      if (v2JoinLink) {
        const joinUrl = result.data.joinUrl || "";
        v2JoinLink.textContent = joinUrl ? `${getV2Origin()}${joinUrl}` : "not set";
      }
    } else {
      setError(result.data || { error: "Session create failed" }, "Session create failed");
    }
  });
}

const v2ParticipantsForm = document.getElementById("form-v2-participants");
if (v2ParticipantsForm) {
  v2ParticipantsForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const sessionId = document.getElementById("v2-session-id").value.trim();
    const result = await fetchV2(`/sessions/${sessionId}/participants`, {}, teacherTokenKey);
    if (result.ok) {
      renderList(v2ParticipantsList, result.data, "studentName", (item) =>
        `score ${item.score}/${item.totalQuestions} | answered ${item.answeredCount}`
      );
      setOutput(result.data, "Participants loaded");
    } else {
      setError(result.data || { error: "Participants load failed" }, "Participants load failed");
    }
  });
}

const v2JoinForm = document.getElementById("form-v2-join");
if (v2JoinForm) {
  v2JoinForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      joinCode: document.getElementById("v2-join-code-input").value.trim(),
      password: document.getElementById("v2-join-password").value,
      studentName: document.getElementById("v2-student-name").value.trim(),
    };
    const result = await fetchV2("/sessions/join", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    if (result.ok) {
      setStoredToken(studentTokenKey, result.data.token);
      setTokenDisplay(v2StudentToken, result.data.token);
      setOutput(result.data, "Student joined");
    } else {
      setError(result.data || { error: "Join failed" }, "Join failed");
    }
  });
}

const v2LoadSessionBtn = document.getElementById("v2-load-session");
if (v2LoadSessionBtn) {
  v2LoadSessionBtn.addEventListener("click", async () => {
    const result = await fetchV2("/student/session", {}, studentTokenKey);
    if (result.ok) {
      if (v2StudentSession) {
        v2StudentSession.innerHTML = "";
        result.data.questions?.forEach((q) => {
          const card = document.createElement("div");
          card.className = "data-item";
          const title = document.createElement("strong");
          title.textContent = q.questionStem;
          const meta = document.createElement("span");
          meta.textContent = `options: ${q.possibleAnswers.length}`;
          const idLine = document.createElement("span");
          idLine.className = "data-id";
          idLine.textContent = `id: ${q.id}`;
          const copyButton = document.createElement("button");
          copyButton.className = "copy-btn";
          copyButton.textContent = "Copy ID";
          copyButton.addEventListener("click", () => copyToClipboard(q.id));
          card.appendChild(title);
          card.appendChild(meta);
          card.appendChild(idLine);
          card.appendChild(copyButton);
          v2StudentSession.appendChild(card);
        });
      }
      setOutput(result.data, "Student session loaded");
    } else {
      setError(result.data || { error: "Load session failed" }, "Load session failed");
    }
  });
}

const v2AnswerForm = document.getElementById("form-v2-answer");
if (v2AnswerForm) {
  v2AnswerForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const questionId = document.getElementById("v2-answer-question-id").value.trim();
    const payload = { answerChoice: Number.parseInt(document.getElementById("v2-answer-choice").value, 10) };
    const result = await fetchV2(`/student/answers/${questionId}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    }, studentTokenKey);
    if (result.ok) {
      setOutput(result.data, "Answer submitted (v2)");
    } else {
      setError(result.data || { error: "Answer failed" }, "Answer failed");
    }
  });
}

const v2ExportSessionBtn = document.getElementById("v2-export-session");
if (v2ExportSessionBtn) {
  v2ExportSessionBtn.addEventListener("click", async () => {
    const result = await fetchV2("/student/session", {}, studentTokenKey);
    if (result.ok) {
      downloadJson(`student-session-${result.data.participantId || "export"}.json`, result.data);
      setOutput(result.data, "Student session exported");
    } else {
      setError(result.data || { error: "Export failed" }, "Export failed");
    }
  });
}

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
