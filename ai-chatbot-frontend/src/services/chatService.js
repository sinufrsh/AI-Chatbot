const API_BASE_URL = "http://localhost:8080/api/chat";

export async function createConversation(title) {
    const response = await fetch(
        `${API_BASE_URL}/new?title=${encodeURIComponent(title)}`,
        {
            method: "POST"
        }
    );

    if (!response.ok) {
        throw new Error("Failed to create conversation");
    }

    const conversationId = await response.json();

    return conversationId;
}


export async function sendMessage(conversationId, question) {
    const response = await fetch(API_BASE_URL, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ question, conversationId })
    });

    if (!response.ok) {
        const errorBody = await response.text();

        console.error("Backend error:", response.status, errorBody);

        throw new Error(
            `Failed to send message: ${response.status} - ${errorBody}`
        );
    }

    return await response.json();
}

export async function getAllConversations() {
    const response = await fetch(`${API_BASE_URL}/conversations`);

    if (!response.ok) {
        throw new Error("Failed to fetch conversations");
    }

    return await response.json();
}

export async function getMessages(conversationId) {
    const response = await fetch(
        `${API_BASE_URL}/${conversationId}/messages`
    );

    if (!response.ok) {
        throw new Error("Failed to fetch messages");
    }

    return await response.json();
}

export async function updateConversationTitle(conversationId, title) {
    const response = await fetch(
        `${API_BASE_URL}/${conversationId}/title?title=${encodeURIComponent(title)}`,
        {
            method: "PUT"
        }
    );

    if (!response.ok) {
        throw new Error("Failed to update conversation title");
    }

    return await response.json();
}