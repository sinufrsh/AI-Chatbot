
function Sidebar({
    conversations,
    activeConversationId,
    onNewChat,
    onSelectConversation
}) {

    return (
        <aside className="w-72 bg-slate-900 text-white h-screen p-5">

            <h1 className="text-xl font-bold mb-6">
                🤖 AI Chatbot
            </h1>

            <button
                onClick={onNewChat}
                className="w-full bg-blue-600 hover:bg-blue-700
        py-3 rounded-lg font-medium mb-8"
            >
                + New Chat
            </button>

            <h2 className="text-xs text-slate-400 font-semibold mb-4">
                RECENT CHATS
            </h2>

            <div className="space-y-2">

                {conversations.map(conversation => (

                    <button
                        key={conversation.id}
                        onClick={() => onSelectConversation(conversation.id)}
                        className={`w-full text-left p-3 rounded-lg text-sm
              ${activeConversationId === conversation.id
                                ? "bg-slate-700 text-white"
                                : "text-slate-300 hover:bg-slate-800"
                            }`}
                    >
                        {conversation.title}
                    </button>

                ))}

            </div>

        </aside>
    );
}

export default Sidebar;
