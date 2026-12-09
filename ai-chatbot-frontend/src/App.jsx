import {
  createConversation,
  sendMessage,
  getAllConversations,
  getMessages,
  updateConversationTitle as updateConversationTitleApi
} from "./services/chatService";
import { useState, useEffect } from "react";
import Sidebar from "./components/Sidebar";
import ChatWindow from "./components/ChatWindow";

function App() {

  const [error, setError] = useState(null);

  const [conversations, setConversations] = useState([]);

  const [activeConversationId, setActiveConversationId] =
    useState(null);

  const [chatHistories, setChatHistories] = useState({
    1: [
      {
        id: 1,
        role: "user",
        content: "What is Java?"
      },
      {
        id: 2,
        role: "assistant",
        content: "Java is an object-oriented programming language."
      }
    ],
    2: [
      {
        id: 3,
        role: "user",
        content: "What is Spring Boot?"
      },
      {
        id: 4,
        role: "assistant",
        content: "Spring Boot simplifies Spring application development."
      }
    ]
  });

  const [loading, setLoading] = useState(false);

  useEffect(() => {
    async function loadConversations() {
      try {
        setError(null);

        const data = await getAllConversations();

        setConversations(data);

      } catch (error) {
        setError(error.message);
      }
    }

    loadConversations();

  }, []);

  async function updateConversationTitle(conversationId, question) {
    const conversation = conversations.find(
      item => item.id === conversationId
    );


    if (!conversation || conversation.title === "New Chat") {
      const newTitle = question.slice(0, 30);

      await updateConversationTitleApi(conversationId, newTitle);

      setConversations(previous =>
        previous.map(item =>
          item.id === conversationId
            ? { ...item, title: newTitle }
            : item
        )
      );
    }
  }

  async function handleNewChat() {
    try {
      setError(null);

      const newId = await createConversation("New Chat");

      setConversations(previous => [
        { id: newId, title: "New Chat" },
        ...previous
      ]);

      setChatHistories(previous => ({
        ...previous,
        [newId]: []
      }));

      setActiveConversationId(newId);

    } catch (error) {
      setError(error.message);
    }
  }

  async function handleSelectConversation(id) {
    try {
      setError(null);
      setActiveConversationId(id);

      const data = await getMessages(id);

      const formattedMessages = data.map(message => ({
        id: message.id,
        role: message.role === "model" ? "assistant" : "user",
        content: message.content
      }));

      setChatHistories(previous => ({
        ...previous,
        [id]: formattedMessages
      }));

    } catch (error) {
      setError(error.message);
    }
  }

  async function handleSend(question) {
    if (!question.trim() || loading) return;

    let conversationId = activeConversationId;

    try {
      setError(null);
      setLoading(true);


      if (!conversationId) {
        conversationId = await createConversation("New Chat");

        setConversations(previous => [
          { id: conversationId, title: "New Chat" },
          ...previous
        ]);

        setChatHistories(previous => ({
          ...previous,
          [conversationId]: []
        }));

        setActiveConversationId(conversationId);
      }


      const userMessage = {
        id: Date.now(),
        role: "user",
        content: question
      };

      setChatHistories(previous => ({
        ...previous,
        [conversationId]: [
          ...(previous[conversationId] || []),
          userMessage
        ]
      }));
      await updateConversationTitle(conversationId, question);

      const data = await sendMessage(conversationId, question);


      const assistantMessage = {
        id: Date.now() + 1,
        role: "assistant",
        content: data.answer
      };

      setChatHistories(previous => ({
        ...previous,
        [conversationId]: [
          ...(previous[conversationId] || []),
          assistantMessage
        ]
      }));

    } catch (error) {
      setError(error.message);

    } finally {
      setLoading(false);
    }
  }

  const messages =
    activeConversationId === null
      ? []
      : chatHistories[activeConversationId] || [];


  return (
    <div className="flex h-screen">

      <Sidebar
        conversations={conversations}
        activeConversationId={activeConversationId}
        onNewChat={handleNewChat}
        onSelectConversation={handleSelectConversation}
      />

      <ChatWindow
        messages={messages}
        onSend={handleSend}
        loading={loading}
        error={error}
      />

    </div>
  );
}

export default App;
