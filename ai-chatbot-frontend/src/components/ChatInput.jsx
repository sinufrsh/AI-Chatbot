
import { useState } from "react";

function ChatInput({ onSend, loading }) {

    const [message, setMessage] = useState("");

    function handleSend() {
        if (!message.trim() || loading) return;

        onSend(message);
        setMessage("");
    }

    return (
        <div className="w-full max-w-3xl p-4">

            <div className="flex items-center gap-3 bg-slate-800
        border border-slate-700 rounded-xl p-3">

                <input
                    type="text"
                    value={message}
                    disabled={loading}
                    onChange={(e) => setMessage(e.target.value)}
                    onKeyDown={(e) => {
                        if (e.key === "Enter") handleSend();
                    }}
                    placeholder="Message AI Chatbot..."
                    className="flex-1 bg-transparent outline-none text-white placeholder-slate-400"
                />

                <button
                    onClick={handleSend}
                    disabled={loading}
                    className="bg-blue-600 hover:bg-blue-700 disabled:bg-slate-600 disabled:cursor-not-allowed
                     text-white px-5 py-2 rounded-lg"
                >
                    {loading ? "Sending..." : "Send"}
                </button>

            </div>

            <p className="text-xs text-slate-500 text-center mt-3">
                AI can make mistakes. Verify important information.
            </p>

        </div>
    );
}

export default ChatInput;
