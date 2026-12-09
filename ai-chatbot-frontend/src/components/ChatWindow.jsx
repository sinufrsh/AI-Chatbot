
import { useEffect, useRef } from "react";
import ChatInput from "./ChatInput";

function ChatWindow({ messages, onSend, loading, error }) {

    const bottomRef = useRef(null);

    useEffect(() => {
        bottomRef.current?.scrollIntoView({
            behavior: "smooth"
        });
    }, [messages, loading, error]);

    async function handleSend(question) {
        onSend(question);
    }

    return (
        <main className="flex-1 h-screen bg-slate-950 text-white flex flex-col">

            <div className="flex-1 overflow-y-auto p-6">

                {messages.length === 0 ? (
                    <div className="h-full flex flex-col items-center justify-center">
                        <h2 className="text-3xl font-bold mb-3">
                            How can I help you today?
                        </h2>

                        <p className="text-slate-400">
                            Ask me anything about programming.
                        </p>
                    </div>
                ) : (
                    <div className="max-w-3xl mx-auto space-y-6">

                        {messages.map(msg => (
                            <div
                                key={msg.id}
                                className={`flex ${msg.role === "user"
                                    ? "justify-end"
                                    : "justify-start"
                                    }`}
                            >
                                <div
                                    className={`max-w-[80%] rounded-xl px-4 py-3 ${msg.role === "user"
                                        ? "bg-blue-600 text-white"
                                        : "bg-slate-800 text-slate-200"
                                        }`}
                                >
                                    {msg.content}
                                </div>
                            </div>
                        ))}

                    </div>
                )}

                {error && (
                    <div className="max-w-3xl mx-auto w-full mt-4">
                        <div className="bg-red-900/30 border border-red-700 text-red-300 rounded-lg p-3">
                            {error}
                        </div>
                    </div>
                )}

                {loading && (
                    <div className="max-w-3xl mx-auto mt-4">
                        <div className="bg-slate-800 text-slate-400 rounded-xl px-4 py-3 inline-block">
                            AI is thinking...
                        </div>
                    </div>
                )}

                <div ref={bottomRef} />

            </div>

            <div className="flex justify-center">
                <ChatInput onSend={handleSend} loading={loading} />
            </div>

        </main>
    );
}

export default ChatWindow;
