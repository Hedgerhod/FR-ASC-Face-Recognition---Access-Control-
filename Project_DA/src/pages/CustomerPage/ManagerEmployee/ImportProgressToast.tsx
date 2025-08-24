import { SERVICE_ENDPOINTS } from "@/environment/serviceEndpoints";
import React, { useEffect, useRef, useState } from "react";

interface ImportProgressToastProps {
  jobId: string;
  onClose: () => void;
}

interface ProgressData {
  jobId: string;
  status: string;
  progressPercentage: number;
  currentStep: string;
  processedRecords: number;
  totalRecords: number;
  errorMessage?: string;
}

const ImportProgressToast: React.FC<ImportProgressToastProps> = ({
  jobId,
  onClose,
}) => {
  const [progress, setProgress] = useState<ProgressData>({
    jobId,
    status: "PROCESSING",
    progressPercentage: 0,
    currentStep: "Starting import...",
    processedRecords: 0,
    totalRecords: 0,
  });
  const [error, setError] = useState<string | null>(null);
  const abortControllerRef = useRef<AbortController | null>(null);
  const [showDone, setShowDone] = useState(false);

  useEffect(() => {
    if (!jobId) return;

    const token = localStorage.getItem("accessToken");
    const url = `${SERVICE_ENDPOINTS.customer}/registered-persons/import/zip-progress-stream/${jobId}`;

    // Create AbortController for cancellation
    const abortController = new AbortController();
    abortControllerRef.current = abortController;

    const connectToSSE = async () => {
      try {
        const response = await fetch(url, {
          headers: {
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
            Accept: "text/event-stream",
          },
          signal: abortController.signal,
        });

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }

        const reader = response.body?.getReader();
        if (!reader) {
          throw new Error("Failed to get response reader");
        }

        const decoder = new TextDecoder();
        let buffer = "";

        // Add heartbeat to keep connection alive
        const heartbeatInterval = setInterval(() => {
          if (abortController.signal.aborted) {
            clearInterval(heartbeatInterval);
          }
        }, 30000);

        try {
          while (true) {
            const { done, value } = await reader.read();

            if (done) {
              clearInterval(heartbeatInterval);
              break;
            }

            // Process the chunk immediately without buffering
            const chunk = decoder.decode(value, { stream: true });
            buffer += chunk;

            // Process complete lines immediately
            let newlineIndex;
            while ((newlineIndex = buffer.indexOf("\n")) !== -1) {
              const line = buffer.slice(0, newlineIndex).trim();
              buffer = buffer.slice(newlineIndex + 1);

              if (line.startsWith("data:")) {
                try {
                  const jsonStr = line.substring(5).trim();
                  if (jsonStr && jsonStr !== "") {
                    const data: ProgressData = JSON.parse(jsonStr);

                    setProgress(data);
                    setError(null);

                    // Close connection if job is completed
                    if (
                      data.status === "COMPLETED" ||
                      data.status === "FAILED" ||
                      data.progressPercentage >= 100
                    ) {
                      clearInterval(heartbeatInterval);
                      abortController.abort();
                      return;
                    }
                  }
                } catch (parseError) {
                  console.error("SSE parse error:", parseError, "Line:", line);
                }
              } else if (line.startsWith("event:error")) {
                console.error("Server sent error event");
                setError("Server error occurred");
                clearInterval(heartbeatInterval);
                abortController.abort();
                return;
              } else if (line.startsWith(":")) {
                // Comment line - ignore
              } else if (line === "") {
                // Empty line is normal in SSE
                continue;
              } else {
                // Unknown line format - ignore
              }
            }
          }
        } finally {
          clearInterval(heartbeatInterval);
        }
      } catch (fetchError: unknown) {
        if (fetchError instanceof Error && fetchError.name === "AbortError") {
          return;
        }

        console.error("SSE connection error:", fetchError);
        setError("Connection error. Retrying...");

        // Retry after 5 seconds if not aborted
        if (!abortController.signal.aborted) {
          setTimeout(() => {
            if (!abortController.signal.aborted) {
              connectToSSE();
            }
          }, 5000);
        }
      }
    };

    connectToSSE();

    return () => {
      if (abortControllerRef.current) {
        abortControllerRef.current.abort();
        abortControllerRef.current = null;
      }
    };
  }, [jobId]);

  useEffect(() => {
    if (progress.status === "COMPLETED" && !progress.errorMessage) {
      const timer = setTimeout(() => setShowDone(true), 1000);
      return () => clearTimeout(timer);
    } else {
      setShowDone(false);
    }
  }, [progress.status, progress.errorMessage]);

  // Luôn hiển thị progress mặc định, chỉ ẩn nếu có lỗi
  if (!progress && error) return null;

  return (
    <div className="fixed bottom-4 right-4 z-50 w-96 max-w-full">
      <div className="bg-white border-l-4 border-purple-500 shadow-lg rounded-lg p-4 mb-2">
        <div className="flex items-center justify-between mb-2">
          <div className="font-semibold text-purple-700 flex items-center gap-2">
            <span role="img" aria-label="import">
              📦
            </span>{" "}
            Import Progress
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-700 p-1"
          >
            ×
          </button>
        </div>
        {error ? (
          <div className="text-red-500 text-sm">{error}</div>
        ) : (
          progress && (
            <>
              {progress.status === "COMPLETED" &&
              !progress.errorMessage &&
              showDone ? (
                <div className="flex flex-col justify-center items-center py-2">
                  <svg
                    className="text-green-500"
                    width="32"
                    height="32"
                    fill="none"
                    viewBox="0 0 24 24"
                  >
                    <circle
                      cx="12"
                      cy="12"
                      r="12"
                      fill="currentColor"
                      opacity="0.15"
                    />
                    <path
                      d="M7 13l3 3 7-7"
                      stroke="currentColor"
                      strokeWidth="2"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                  </svg>
                  <span className="font-bold text-green-600 text-base">
                    Done
                  </span>
                </div>
              ) : progress.status === "FAILED" || progress.errorMessage ? (
                <div className="flex flex-col justify-center items-center py-2">
                  <svg
                    className="text-red-500"
                    width="32"
                    height="32"
                    fill="none"
                    viewBox="0 0 24 24"
                  >
                    <circle
                      cx="12"
                      cy="12"
                      r="12"
                      fill="currentColor"
                      opacity="0.15"
                    />
                    <path
                      d="M9 9l6 6M15 9l-6 6"
                      stroke="currentColor"
                      strokeWidth="2"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                  </svg>
                  <span className="font-bold text-red-600 text-base">
                    Failed
                  </span>
                  {progress.errorMessage && (
                    <div className="mt-2 text-red-500 text-xs text-center max-w-full break-words">
                      {progress.errorMessage}
                    </div>
                  )}
                </div>
              ) : (
                <div className="relative w-full bg-gray-200 rounded-full h-5 overflow-hidden mb-2">
                  <div
                    className={`h-5 rounded-full transition-all duration-300 ${
                      progress.status === "FAILED"
                        ? "bg-red-400"
                        : progress.status === "COMPLETED"
                        ? "bg-green-500"
                        : "bg-gradient-to-r from-purple-500 via-indigo-500 to-blue-500"
                    }`}
                    style={{ width: `${progress.progressPercentage}%` }}
                  ></div>
                  <span className="absolute inset-0 flex items-center justify-center font-bold text-white text-base drop-shadow">
                    {progress.progressPercentage}%
                  </span>
                </div>
              )}
              {/* Đã bỏ dòng currentStep và Records theo yêu cầu */}
              {/* Đã xóa dòng Import completed! theo yêu cầu */}
              {/* Error message now displayed in Failed state above */}
            </>
          )
        )}
      </div>
    </div>
  );
};

export default ImportProgressToast;
