const state = {
    currentUser: null,
    token: sessionStorage.getItem("jwt"),
    users: [],
    selectedUser: null,
    messages: new Map(),
    socket: null
};

const elements = {
    authView: document.querySelector("#authView"),
    messagingView: document.querySelector("#messagingView"),

    loginForm: document.querySelector("#loginForm"),
    registerForm: document.querySelector("#registerForm"),
    authFeedback: document.querySelector("#authFeedback"),

    currentUsername:
        document.querySelector("#currentUsername"),
    logoutButton:
        document.querySelector("#logoutButton"),
    refreshUsersButton:
        document.querySelector("#refreshUsersButton"),

    usersList: document.querySelector("#usersList"),
    usersFeedback:
        document.querySelector("#usersFeedback"),

    conversationUsername:
        document.querySelector("#conversationUsername"),
    conversationPresence:
        document.querySelector("#conversationPresence"),
    conversationFeedback:
        document.querySelector("#conversationFeedback"),

    messagesList:
        document.querySelector("#messagesList"),
    messageForm:
        document.querySelector("#messageForm"),
    messageInput:
        document.querySelector("#messageInput"),
    sendButton:
        document.querySelector("#sendButton"),
    backButton:
        document.querySelector("#backButton")
};

function showFeedback(element, message, success = false) {
    element.textContent = message;
    element.classList.remove("hidden", "success");

    if (success) {
        element.classList.add("success");
    }
}

function hideFeedback(element) {
    element.textContent = "";
    element.classList.add("hidden");
    element.classList.remove("success");
}

function showAuthView() {
    elements.authView.classList.remove("hidden");
    elements.messagingView.classList.add("hidden");
}

function showMessagingView() {
    elements.authView.classList.add("hidden");
    elements.messagingView.classList.remove("hidden");

    elements.currentUsername.textContent =
        state.currentUser.username;
}

async function handleLogin(event) {
    event.preventDefault();
    hideFeedback(elements.authFeedback);

    const data = new FormData(elements.loginForm);
    const username = data.get("username").trim();
    const motDePasse = data.get("motDePasse");

    try {
        const response = await API.login(
            username,
            motDePasse
        );

        state.token = response.token;
        state.currentUser = {
            id: response.utilisateurId,
            username: response.username
        };

        sessionStorage.setItem("jwt", response.token);
        sessionStorage.setItem(
            "currentUser",
            JSON.stringify(state.currentUser)
        );

        showMessagingView();
        await loadUsers();
        connectWebSocket();

        elements.loginForm.reset();

    } catch (error) {
        showFeedback(
            elements.authFeedback,
            error.message
        );
    }
}

async function handleRegister(event) {
    event.preventDefault();
    hideFeedback(elements.authFeedback);

    const data = new FormData(elements.registerForm);
    const username = data.get("username").trim();
    const motDePasse = data.get("motDePasse");

    try {
        await API.register(username, motDePasse);

        elements.registerForm.reset();

        document.querySelector("#loginUsername").value =
            username;

        showFeedback(
            elements.authFeedback,
            "Compte créé. Vous pouvez maintenant vous connecter.",
            true
        );

    } catch (error) {
        showFeedback(
            elements.authFeedback,
            error.message
        );
    }
}

async function loadUsers() {
    hideFeedback(elements.usersFeedback);

    try {
        const users = await API.getUsers();

        state.users = users.filter(
            user => user.id !== state.currentUser.id
        );

        renderUsers();

        if (state.selectedUser) {
            const updatedUser = state.users.find(
                user => user.id === state.selectedUser.id
            );

            if (updatedUser) {
                state.selectedUser = updatedUser;
                updateConversationHeader();
            }
        }

    } catch (error) {
        if (error.status === 401) {
            logout();
            return;
        }

        showFeedback(
            elements.usersFeedback,
            error.message
        );
    }
}

function renderUsers() {
    elements.usersList.replaceChildren();

    if (state.users.length === 0) {
        const item = document.createElement("li");
        item.className = "empty-state";
        item.textContent = "Aucun autre utilisateur.";
        elements.usersList.append(item);
        return;
    }

    for (const user of state.users) {
        const listItem = document.createElement("li");
        const button = document.createElement("button");

        button.type = "button";
        button.className = "user-item";

        if (state.selectedUser?.id === user.id) {
            button.classList.add("selected");
        }

        const dot = document.createElement("span");
        dot.className = "presence-dot";

        if (user.connecte) {
            dot.classList.add("online");
        }

        const details = document.createElement("span");
        details.className = "user-details";

        const username = document.createElement("strong");
        username.textContent = user.username;

        const status = document.createElement("span");
        status.className = "user-status";
        status.textContent =
            user.connecte ? "En ligne" : "Hors ligne";

        details.append(username, status);
        button.append(dot, details);

        button.addEventListener(
            "click",
            () => selectUser(user.id)
        );

        listItem.append(button);
        elements.usersList.append(listItem);
    }
}

async function selectUser(userId) {
    const user = state.users.find(
        current => current.id === userId
    );

    if (!user) {
        return;
    }

    state.selectedUser = user;
    renderUsers();
    updateConversationHeader();

    elements.messagingView.classList.add(
        "conversation-open"
    );

    elements.messageInput.disabled = false;
    elements.sendButton.disabled = false;
    elements.messageInput.focus();

    await loadConversation(user.id);
	markConversationAsRead(user.id);
	
}

function updateConversationHeader() {
    if (!state.selectedUser) {
        elements.conversationUsername.textContent =
            "Sélectionnez un utilisateur";

        elements.conversationPresence.textContent = "";
        return;
    }

    elements.conversationUsername.textContent =
        state.selectedUser.username;

    elements.conversationPresence.textContent =
        state.selectedUser.connecte
        ? "En ligne"
        : "Hors ligne";
}

async function loadConversation(interlocuteurId) {
    hideFeedback(elements.conversationFeedback);

    elements.messagesList.innerHTML =
        '<p class="empty-state">Chargement…</p>';

    try {
        const messages = await API.getConversation(
            interlocuteurId
        );

        state.messages.set(interlocuteurId, messages);
        renderMessages();

    } catch (error) {
        showFeedback(
            elements.conversationFeedback,
            error.message
        );

        elements.messagesList.replaceChildren();
    }
}

function renderMessages() {
    elements.messagesList.replaceChildren();

    if (!state.selectedUser) {
        return;
    }

    const messages =
        state.messages.get(state.selectedUser.id) || [];

    if (messages.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent =
            "Aucun message dans cette conversation.";

        elements.messagesList.append(empty);
        return;
    }

    for (const message of messages) {
        elements.messagesList.append(
            createMessageElement(message)
        );
    }

    scrollMessagesToBottom();
}

function createMessageElement(message) {
    const article = document.createElement("article");
    article.className = "message";

    if (message.expediteurId === state.currentUser.id) {
        article.classList.add("sent");
    }

    article.dataset.messageId = message.id;

    const content = document.createElement("p");
    content.className = "message-content";
    content.textContent = message.contenu;

    const meta = document.createElement("div");
    meta.className = "message-meta";

    const date = document.createElement("span");
    date.textContent = formatTime(message.dateEnvoi);

    const status = document.createElement("span");

    if (message.expediteurId === state.currentUser.id) {
        status.textContent = formatStatus(message.statut);
    }

    meta.append(date, status);
    article.append(content, meta);

    return article;
}

function formatTime(value) {
    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {
        return "";
    }

    return new Intl.DateTimeFormat(
        "fr-FR",
        {
            hour: "2-digit",
            minute: "2-digit"
        }
    ).format(date);
}

function formatStatus(status) {
    switch (status) {
        case "LIVRE":
            return "✓✓";
        case "LU":
            return "✓✓ Lu";
        case "ENVOYE":
        default:
            return "✓";
    }
}

function scrollMessagesToBottom() {
    elements.messagesList.scrollTop =
        elements.messagesList.scrollHeight;
}

function getWebSocketUrl() {
    const protocol =
        window.location.protocol === "https:"
        ? "wss:"
        : "ws:";

    return `${protocol}//${window.location.host}`
        + `/ws/messages?token=${encodeURIComponent(state.token)}`;
}

function connectWebSocket() {
    if (
        state.socket
        && (
            state.socket.readyState === WebSocket.OPEN
            || state.socket.readyState === WebSocket.CONNECTING
        )
    ) {
        return;
    }

    state.socket = new WebSocket(getWebSocketUrl());

    state.socket.addEventListener(
        "open",
        () => {
            hideFeedback(elements.conversationFeedback);
        }
    );

    state.socket.addEventListener(
        "message",
        event => {
            try {
                const payload = JSON.parse(event.data);
                handleWebSocketEvent(payload);
            } catch {
                showFeedback(
                    elements.conversationFeedback,
                    "Réponse WebSocket invalide"
                );
            }
        }
    );

    state.socket.addEventListener(
        "close",
        () => {
            if (state.token) {
                showFeedback(
                    elements.conversationFeedback,
                    "Connexion temps réel interrompue."
                );
            }
        }
    );

    state.socket.addEventListener(
        "error",
        () => {
            showFeedback(
                elements.conversationFeedback,
                "Erreur de connexion WebSocket."
            );
        }
    );
}

function handleWebSocketEvent(payload) {
    switch (payload.type) {
        case "CONNEXION_ETABLIE":
            break;

        case "PRESENCE":
            updatePresence(payload);
            break;

        case "MESSAGE":
            receiveMessage(payload);
            break;

        case "MESSAGE_ENVOYE":
            confirmMessage(payload);
            break;

        case "ERREUR":
            showFeedback(
                elements.conversationFeedback,
                payload.message || "Erreur WebSocket"
            );
		case "MESSAGE_LU":
			handleMessagesRead(payload);
            break;

        default:
            console.warn(
                "Événement WebSocket inconnu",
                payload
            );
    }
}

function updatePresence(payload) {
    const user = state.users.find(
        current => current.id === payload.utilisateurId
    );

    if (!user) {
        loadUsers();
        return;
    }

    user.connecte = payload.connecte;
    renderUsers();

    if (state.selectedUser?.id === user.id) {
        state.selectedUser = user;
        updateConversationHeader();
    }
}

function receiveMessage(payload) {
    const interlocuteurId =
        payload.expediteurId === state.currentUser.id
        ? payload.destinataireId
        : payload.expediteurId;

    const conversation =
        state.messages.get(interlocuteurId) || [];

    if (!conversation.some(
        message => message.id === payload.messageId
    )) {
        conversation.push(normalizeWebSocketMessage(payload));
        state.messages.set(interlocuteurId, conversation);
    }

    if (state.selectedUser?.id === interlocuteurId) {
        renderMessages();
		markConversationAsRead(interlocuteurId);
    }
}

function confirmMessage(payload) {
    const interlocuteurId = payload.destinataireId;
    const conversation =
        state.messages.get(interlocuteurId) || [];

    const index = conversation.findIndex(
        message =>
            message.id === payload.messageId
            || (
                message.tempId
                && message.contenu === payload.contenu
            )
    );

    const normalized =
        normalizeWebSocketMessage(payload);

    if (index >= 0) {
        conversation[index] = normalized;
    } else {
        conversation.push(normalized);
    }

    state.messages.set(interlocuteurId, conversation);

    if (state.selectedUser?.id === interlocuteurId) {
        renderMessages();
    }
}

function normalizeWebSocketMessage(payload) {
    return {
        id: payload.messageId,
        expediteurId: payload.expediteurId,
        expediteurUsername:
            payload.expediteurUsername,
        destinataireId: payload.destinataireId,
        destinataireUsername:
            payload.destinataireUsername,
        contenu: payload.contenu,
        dateEnvoi: payload.dateEnvoi,
        statut: payload.statut
    };
}

function handleSendMessage(event) {
    event.preventDefault();
    hideFeedback(elements.conversationFeedback);

    if (!state.selectedUser) {
        return;
    }

    const contenu = elements.messageInput.value.trim();

    if (!contenu) {
        return;
    }

    if (
        !state.socket
        || state.socket.readyState !== WebSocket.OPEN
    ) {
        showFeedback(
            elements.conversationFeedback,
            "La connexion temps réel n’est pas disponible."
        );
        return;
    }

    state.socket.send(
        JSON.stringify({
            type: "MESSAGE",
            destinataireId: state.selectedUser.id,
            contenu
        })
    );

    elements.messageInput.value = "";
    resizeMessageInput();
    elements.messageInput.focus();
}

function resizeMessageInput() {
    elements.messageInput.style.height = "auto";

    elements.messageInput.style.height =
        `${Math.min(
            elements.messageInput.scrollHeight,
            140
        )}px`;
}

function logout() {
    if (
        state.socket
        && state.socket.readyState === WebSocket.OPEN
    ) {
        state.socket.close(1000, "Déconnexion");
    }

    sessionStorage.removeItem("jwt");
    sessionStorage.removeItem("currentUser");

    state.token = null;
    state.currentUser = null;
    state.users = [];
    state.selectedUser = null;
    state.messages.clear();
    state.socket = null;

    elements.messagingView.classList.remove(
        "conversation-open"
    );

    showAuthView();
}

function restoreSession() {
    const storedUser =
        sessionStorage.getItem("currentUser");

    if (!state.token || !storedUser) {
        showAuthView();
        return;
    }

    try {
        state.currentUser = JSON.parse(storedUser);

        showMessagingView();
        loadUsers();
        connectWebSocket();

    } catch {
        logout();
    }
}

elements.loginForm.addEventListener(
    "submit",
    handleLogin
);

elements.registerForm.addEventListener(
    "submit",
    handleRegister
);

elements.messageForm.addEventListener(
    "submit",
    handleSendMessage
);

elements.logoutButton.addEventListener(
    "click",
    logout
);

elements.refreshUsersButton.addEventListener(
    "click",
    loadUsers
);

elements.backButton.addEventListener(
    "click",
    () => {
        elements.messagingView.classList.remove(
            "conversation-open"
        );
    }
);

elements.messageInput.addEventListener(
    "input",
    resizeMessageInput
);

elements.messageInput.addEventListener(
    "keydown",
    event => {
        if (
            event.key === "Enter"
            && !event.shiftKey
        ) {
            event.preventDefault();
            elements.messageForm.requestSubmit();
        }
    }
);

function markConversationAsRead(expediteurId) {
    if (
        !expediteurId
        || !state.socket
        || state.socket.readyState !== WebSocket.OPEN
    ) {
        return;
    }

    state.socket.send(
        JSON.stringify({
            type: "MESSAGE_LU",
            expediteurId
        })
    );
}

function handleMessagesRead(payload) {
    const interlocuteurId =
        payload.lecteurId === state.currentUser.id
        ? payload.expediteurId
        : payload.lecteurId;

    const conversation =
        state.messages.get(interlocuteurId) || [];

    const idsLus = new Set(
        payload.messageIds || []
    );

    for (const message of conversation) {
        if (idsLus.has(message.id)) {
            message.statut = "LU";
        }
    }

    state.messages.set(
        interlocuteurId,
        conversation
    );

    if (state.selectedUser?.id === interlocuteurId) {
        renderMessages();
    }
}
restoreSession();