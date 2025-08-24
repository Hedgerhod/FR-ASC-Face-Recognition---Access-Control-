import axios from "axios";
import React, { useEffect, useRef, useState } from "react";
import { MdLogin, MdLogout } from "react-icons/md";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";
import {
  fetchSecurityGuardControlPointService,
  logControlPointAssignmentService,
  logControlPointChangeService,
} from "../../service/customer/securityGuard.service";
import {
  AccessDirection,
  type IBEControlPointFromAPI,
} from "../../types/controlPoint.type";
import { SERVICE_ENDPOINTS } from "../../environment/serviceEndpoints";

// Helper function to decode JWT and get userId
const getUserIdFromToken = (): string | null => {
  try {
    const token = localStorage.getItem("accessToken");
    if (!token) return null;

    const payload = token.split(".")[1];
    const decodedPayload = JSON.parse(atob(payload));
    return decodedPayload.sub; // userId in UUID format
  } catch {
    return null;
  }
};

interface DetectionResult {
  success: boolean;
  faces?: Array<{
    liveness: "real" | "fake";
    confidence: number;
    bbox: number[];
    processed_face?: string; // Added for new logic
  }>;
  message?: string;
  processing_time_ms?: number;
}

// interface FaceScanRequest đã bỏ, không còn dùng

const FaceDetection: React.FC = () => {
  const navigate = useNavigate();

  const videoRef = useRef<HTMLVideoElement>(null);
  const canvasRef = useRef<HTMLCanvasElement>(null);

  // Đã tự động detection, không cần isRunning, setIsRunning
  // const [isApiBusy, setIsApiBusy] = useState(false); // Không còn dùng, đã thay bằng isApiBusyRef
  const [lastResult, setLastResult] = useState<DetectionResult | null>(null);

  // Control point for security guard
  const [availableControlPoints, setAvailableControlPoints] = useState<
    IBEControlPointFromAPI[]
  >([]);
  const [selectedControlPoint, setSelectedControlPoint] =
    useState<IBEControlPointFromAPI | null>(null);
  const [loadingControlPoint, setLoadingControlPoint] = useState(false);

  // Access direction state
  const [accessDirection, setAccessDirection] = useState<AccessDirection>(
    AccessDirection.CHECK_IN
  );

  // Ref to track current access direction for immediate access
  const accessDirectionRef = useRef<AccessDirection>(AccessDirection.CHECK_IN);

  // Ref to track current selected control point for immediate access
  const selectedControlPointRef = useRef<IBEControlPointFromAPI | null>(null);

  // API response message state
  const [apiResponseMessage, setApiResponseMessage] = useState<{
    message: string;
    type: "success" | "error";
    timestamp: number;
  } | null>(null);

  // API call status state
  const [apiCallStatus, setApiCallStatus] = useState<
    "idle" | "calling" | "success" | "denied"
  >("idle");

  // Detection states (like HTML version)
  const drawLoopId = useRef<number | null>(null);
  const apiCallIntervalRef = useRef<NodeJS.Timeout | null>(null);
  const currentStream = useRef<MediaStream | null>(null);
  const isApiBusyRef = useRef(false);
  const [detectionStarted, setDetectionStarted] = useState(false);

  const intervalCounterRef = useRef(0);

  // Load security guard's assigned control point on mount
  useEffect(() => {
    loadSecurityGuardControlPoint();
    startCamera();
    // Initialize refs
    accessDirectionRef.current = accessDirection;
    selectedControlPointRef.current = selectedControlPoint;
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    const startDetection = () => {
      startDrawLoop();
      startApiCalls();
      setDetectionStarted(true);
    };

    // Chỉ bắt đầu detection khi có control point được chọn
    if (!detectionStarted && selectedControlPoint) {
      if (videoRef.current && videoRef.current.readyState >= 2) {
        // Video đã sẵn sàng và có control point -> bắt đầu detection
        startDetection();
      } else if (videoRef.current) {
        // Video chưa sẵn sàng -> chờ loadeddata
        const videoElement = videoRef.current;
        const onLoaded = () => {
          startDetection();
        };
        videoElement.addEventListener("loadeddata", onLoaded, {
          once: true,
        });
        return () => {
          videoElement.removeEventListener("loadeddata", onLoaded);
        };
      }
    }

    // Dừng detection nếu không có control point
    if (detectionStarted && !selectedControlPoint) {
      if (apiCallIntervalRef.current) {
        clearInterval(apiCallIntervalRef.current);
        apiCallIntervalRef.current = null;
      }
      if (drawLoopId.current) {
        cancelAnimationFrame(drawLoopId.current);
        drawLoopId.current = null;
      }
      setDetectionStarted(false);
    }
  }, [selectedControlPoint, detectionStarted]); // eslint-disable-line react-hooks/exhaustive-deps

  // Cleanup draw loop when drawLoopId changes
  useEffect(() => {
    return () => {
      if (drawLoopId.current) {
        cancelAnimationFrame(drawLoopId.current);
      }
    };
  }, []);

  // Cleanup interval and camera only on unmount
  useEffect(() => {
    return () => {
      if (apiCallIntervalRef.current) {
        clearInterval(apiCallIntervalRef.current);
      }
      if (currentStream.current) {
        currentStream.current
          .getTracks()
          .forEach((track: MediaStreamTrack) => track.stop());
      }
    };
  }, []); // Empty deps - only on unmount

  // Bỏ theo dõi isRunning

  // Initialize isApiBusy state
  useEffect(() => {
    isApiBusyRef.current = false;
  }, []);

  // Debug detection status
  useEffect(() => {
    // Detection status tracking
  }, [detectionStarted, selectedControlPoint]);

  // Handle space key press to toggle access direction
  useEffect(() => {
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.code === "Space" && event.ctrlKey) {
        event.preventDefault(); // Prevent page scroll
        const newDirection =
          accessDirection === AccessDirection.CHECK_IN
            ? AccessDirection.CHECK_OUT
            : AccessDirection.CHECK_IN;
        setAccessDirection(newDirection);
      }
    };

    window.addEventListener("keydown", handleKeyDown);
    return () => {
      window.removeEventListener("keydown", handleKeyDown);
    };
  }, [accessDirection]); // Add accessDirection as dependency

  // Debug access direction changes
  useEffect(() => {
    // Update ref to track current value
    accessDirectionRef.current = accessDirection;
  }, [accessDirection]);

  // Debug selected control point changes and update ref
  useEffect(() => {
    // Update ref to track current value
    selectedControlPointRef.current = selectedControlPoint;
  }, [selectedControlPoint]);

  // Auto-hide API response message after 2 seconds
  useEffect(() => {
    if (apiResponseMessage) {
      const timer = setTimeout(() => {
        setApiResponseMessage(null);
      }, 2000);
      return () => clearTimeout(timer);
    }
  }, [apiResponseMessage]);

  // Auto-reset API call status after 2 seconds
  useEffect(() => {
    if (apiCallStatus === "success" || apiCallStatus === "denied") {
      const timer = setTimeout(() => {
        setApiCallStatus("idle");
      }, 2000);
      return () => clearTimeout(timer);
    }
  }, [apiCallStatus]);

  const loadSecurityGuardControlPoint = async () => {
    const userId = getUserIdFromToken();

    if (!userId) {
      toast.error("User session expired. Please login again.");
      navigate("/login");
      return;
    }

    setLoadingControlPoint(true);
    try {
      const result = await fetchSecurityGuardControlPointService(userId);
      if (result.isOk()) {
        const data = result.unwrap();
        if (data.data && data.data.length > 0) {
          setAvailableControlPoints(data.data);

          // Auto-select and log if only one control point available
          if (data.data.length === 1) {
            const singleControlPoint = data.data[0];
            setSelectedControlPoint(singleControlPoint);

            // Log automatic control point assignment
            try {
              await logControlPointAssignmentService(
                userId,
                singleControlPoint.id,
                "AUTO_SINGLE"
              );

              toast.success(
                `Assigned to control point: ${singleControlPoint.name}`
              );
            } catch (error) {
              console.warn(
                "Failed to log automatic control point assignment:",
                error
              );
            }
          }
        } else {
          setAvailableControlPoints([]);
          setSelectedControlPoint(null);
        }
      } else {
        toast.error("Failed to load assigned control points");
      }
    } catch (err) {
      toast.error("Error loading control points: " + (err as Error).message);
    } finally {
      setLoadingControlPoint(false);
    }
  };

  const startCamera = async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { width: 1000, height: 750 },
      });
      currentStream.current = stream;
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
      }
    } catch (err) {
      toast.error("Cannot access camera: " + (err as Error).message);
      console.error("Camera error", err);
    }
  };

  // Draw loop (like HTML version)
  const startDrawLoop = () => {
    if (drawLoopId.current) {
      cancelAnimationFrame(drawLoopId.current);
    }

    const draw = () => {
      if (videoRef.current && canvasRef.current) {
        const ctx = canvasRef.current.getContext("2d");
        if (ctx) {
          ctx.drawImage(videoRef.current, 0, 0, 1000, 750);
        }
      }
      drawLoopId.current = requestAnimationFrame(draw);
    };

    draw();
  };

  // Đã tự động detection, không cần stopDrawLoop

  // API calls (like HTML version)
  const startApiCalls = () => {
    // Clear any existing interval first
    if (apiCallIntervalRef.current) {
      clearInterval(apiCallIntervalRef.current);
    }

    // Reset counter
    intervalCounterRef.current = 0;

    const interval = setInterval(() => {
      intervalCounterRef.current++;

      // Chỉ gọi khi không bận
      if (!isApiBusyRef.current) {
        captureAndAnalyze();
      }
    }, 1500); // Tăng interval từ 1s lên 1.5s để giảm lag

    apiCallIntervalRef.current = interval;
  };

  const stopApiCalls = () => {
    if (apiCallIntervalRef.current) {
      clearInterval(apiCallIntervalRef.current);
      apiCallIntervalRef.current = null;
    }
  };

  // Helper: convert base64 string to Blob
  function base64ToBlob(base64: string, mime: string = "image/jpeg") {
    const byteString = atob(base64);
    const ab = new ArrayBuffer(byteString.length);
    const ia = new Uint8Array(ab);
    for (let i = 0; i < byteString.length; i++) {
      ia[i] = byteString.charCodeAt(i);
    }
    return new Blob([ab], { type: mime });
  }

  const captureAndAnalyze = async () => {
    if (isApiBusyRef.current) return;

    // Kiểm tra control point trước khi detect bằng ref để có giá trị chính xác nhất
    const currentControlPoint = selectedControlPointRef.current;
    if (!currentControlPoint) {
      console.warn("No control point selected, skipping detection");
      return;
    }

    isApiBusyRef.current = true;

    try {
      // Validate video and canvas elements
      if (!videoRef.current || !canvasRef.current) {
        console.warn("Video or canvas element not available");
        return;
      }

      const ctx = canvasRef.current.getContext("2d");
      if (!ctx) {
        console.error("Cannot get canvas 2D context");
        return;
      }

      // Draw full video frame
      ctx.drawImage(videoRef.current, 0, 0, 1000, 750); // Get blob (file) from canvas
      const blob: Blob = await new Promise((resolve) =>
        canvasRef.current!.toBlob((b) => resolve(b!), "image/jpeg", 0.8)
      );

      if (!blob || blob.size < 1000) {
        console.warn("Blob too small or invalid:", blob?.size);
        return;
      }

      // Prepare FormData
      const formData = new FormData();
      formData.append("faceImageFile", blob, "capture.jpg");
      if (currentControlPoint) {
        formData.append("controlPointId", String(currentControlPoint.id));
      }

      // Call model Face_Detect (multipart)
      const response = await fetch("http://localhost:5000/liveness", {
        method: "POST",
        body: formData,
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`HTTP ${response.status}: ${errorText}`);
      }

      const result = await response.json();
      setLastResult(result);

      if (result.success && result.faces && result.faces.length > 0) {
        updateStats(result);
        const face = result.faces[0];

        if (face.confidence > 0.95 && face.processed_face && face.liveness === "real") {
          // Dừng detection, gửi processed_face sang API Java, xong mới tiếp tục detection
          stopApiCalls();
          const processedBlob = base64ToBlob(face.processed_face, "image/jpeg");
          try {
            await handleAutoCapture(processedBlob);
          } catch (e) {
            console.error("Error in handleAutoCapture:", e);
            toast.error("Failed to process access control");
          } finally {
            setTimeout(() => {
              startApiCalls();
            }, 3000); // Delay 3s
          }
        }
      }
    } catch (error) {
      console.error("Detection error:", error);
      toast.error("Error during detection: " + (error as Error).message);
    } finally {
      isApiBusyRef.current = false;
    }
  };

  // NEW FEATURE: Auto-capture and call access control API
  const handleAutoCapture = async (imageBlob: Blob) => {
    // Use ref to get current selected control point for immediate access
    const currentControlPoint = selectedControlPointRef.current;

    if (!currentControlPoint) {
      console.error("handleAutoCapture: selectedControlPoint is null!");
      return;
    }

    // Get current state values at the time of execution using ref for immediate access
    const currentAccessDirection = accessDirectionRef.current;

    // Set status to calling when starting API call
    setApiCallStatus("calling");

    try {
      console.log(
        "handleAutoCapture: sending to Java API...",
        "imageBlob:",
        imageBlob,
        "currentControlPoint:",
        currentControlPoint,
        "currentAccessDirection:",
        currentAccessDirection,
        "accessDirection state:",
        accessDirection,
        "AccessDirection enum values:",
        AccessDirection
      );

      const token = localStorage.getItem("accessToken");
      if (!token) {
        throw new Error("No access token found");
      }

      const formData = new FormData();
      formData.append("faceImageFile", imageBlob, "capture.jpg");
      formData.append("controlPointId", String(currentControlPoint.id));
      formData.append("accessDirection", currentAccessDirection);
      formData.append(
        "notes",
        `Auto-capture from control point ${currentControlPoint.name} - ${currentAccessDirection}`
      );

      // Enhanced logging for debugging
      console.log("FormData being sent:");
      console.log("- currentAccessDirection:", currentAccessDirection);
      console.log("- controlPointId:", currentControlPoint.id);
      console.log(
        "- notes:",
        `Auto-capture from control point ${currentControlPoint.name} - ${currentAccessDirection}`
      );

      // Log FormData keys/values for debugging
      for (const pair of formData.entries()) {
        console.log("FormData entry:", pair[0], "=", pair[1]);
      }

      const response = await axios.post(
        `${SERVICE_ENDPOINTS.accessLog}/face-scan/process-control-point-fast`,
        formData,
        {
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "multipart/form-data",
          },
        }
      );

      console.log("handleAutoCapture: Java API response", response);

      const statusCode = response.data.statusCode || response.status;
      const message =
        (response.data.data && response.data.data.message) ||
        response.data.message ||
        "Access processed successfully";

      // Determine access result from response
      const accessGranted = response.data.data?.accessGranted;
      const accessResult = response.data.data?.accessResult;

      // Set API call status based on response
      if (
        accessGranted === true ||
        accessResult === "GRANTED" ||
        statusCode.toString().startsWith("2")
      ) {
        setApiCallStatus("success");
      } else {
        setApiCallStatus("denied");
      }

      // Set API response message instead of toast
      setApiResponseMessage({
        message: message,
        type: statusCode.toString().startsWith("2") ? "success" : "error",
        timestamp: Date.now(),
      });

      console.log("handleAutoCapture: done!");
    } catch (err) {
      console.error("handleAutoCapture: Java API error", err);

      // Set status to denied on error
      setApiCallStatus("denied");

      let errorMessage = "Failed to process access control";
      if (axios.isAxiosError(err)) {
        errorMessage = err.response?.data?.message || err.message;
        errorMessage = `Access control failed: ${errorMessage}`;
      }

      // Set error message instead of toast
      setApiResponseMessage({
        message: errorMessage,
        type: "error",
        timestamp: Date.now(),
      });
    }
  };

  // Update stats (currently not used but kept for future extension)
  const updateStats = (result: DetectionResult) => {
    if (result.faces && result.faces.length > 0) {
      // Reserved for future statistics tracking
      console.log(`Detected ${result.faces.length} face(s)`);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-500 via-purple-600 to-indigo-700 flex flex-col">
      {/* Main Content */}
      <div className="flex-1 flex items-center justify-center p-4">
        <div className="max-w-7xl w-full">
          {/* Main Layout - Side by Side */}
          <div className="flex flex-col xl:flex-row items-center justify-center gap-6 xl:gap-8">
            {/* Left Side - Camera Container */}
            <div className="relative flex justify-center items-center">
              {/* Semi-transparent overlay for better contrast */}
              <div className="absolute inset-0 bg-black/10 rounded-3xl pointer-events-none z-10"></div>
              <div
                className="relative rounded-3xl overflow-hidden shadow-2xl bg-gray-900 border-4 border-white/20"
                style={{
                  width: "min(1000px, 90vw)",
                  aspectRatio: "4/3",
                  height: "auto",
                }}
              >
                <video
                  ref={videoRef}
                  autoPlay
                  playsInline
                  className="w-full h-full object-cover rounded-3xl"
                  style={{
                    transform: "scaleX(-1)",
                    aspectRatio: "4/3",
                  }}
                />
                <canvas
                  ref={canvasRef}
                  width={1000}
                  height={750}
                  className="absolute top-0 left-0 w-full h-full rounded-3xl opacity-0 pointer-events-none"
                  style={{
                    transform: "scaleX(-1)",
                    aspectRatio: "4/3",
                  }}
                />

                {/* Processing indicator - Dashed circle that changes size based on face detection */}
                {(isApiBusyRef.current ||
                  (lastResult?.faces &&
                    lastResult.faces.length > 0 &&
                    lastResult.faces[0].liveness === "real")) && (
                  <div
                    className="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2 border-[3px] border-dashed border-blue-400/70 rounded-full opacity-80 pointer-events-none animate-spin z-15 transition-all duration-300 ease-out"
                    style={{
                      width: `${
                        lastResult?.faces &&
                        lastResult.faces.length > 0 &&
                        lastResult.faces[0].liveness === "real"
                          ? Math.max(
                              15,
                              Math.min(
                                60,
                                ((lastResult.faces[0].bbox[2] -
                                  lastResult.faces[0].bbox[0] +
                                  lastResult.faces[0].bbox[3] -
                                  lastResult.faces[0].bbox[1]) /
                                  1500) *
                                  75
                              )
                            ) + "vmin"
                          : "30vmin"
                      }`,
                      aspectRatio: "1 / 1",
                    }}
                  />
                )}

                {/* Enhanced Status Indicator with All Messages */}
                <div className="absolute top-6 right-6 flex items-center gap-3 z-20">
                  {/* Status Messages - All states shown in corner */}
                  {!selectedControlPoint ? (
                    <div className="bg-amber-500/90 text-white px-3 py-1 rounded-lg text-sm font-medium backdrop-blur-md border border-amber-300 shadow-lg">
                      Select Control Point
                    </div>
                  ) : apiCallStatus === "calling" ? (
                    <div className="bg-blue-500/90 text-white px-3 py-1 rounded-lg text-sm font-medium backdrop-blur-md border border-blue-300">
                      Processing access...
                    </div>
                  ) : apiResponseMessage ? (
                    <div
                      className={`px-3 py-1 rounded-lg text-sm font-medium backdrop-blur-md border-2 ${
                        apiResponseMessage.type === "success"
                          ? "bg-green-500/90 text-white border-green-300"
                          : "bg-red-500/90 text-white border-red-300"
                      }`}
                    >
                      {apiResponseMessage.message}
                    </div>
                  ) : lastResult ? (
                    lastResult.faces && lastResult.faces.length > 0 ? (
                      <div
                        className={`px-3 py-1 rounded-lg text-sm font-medium backdrop-blur-md border-2 ${
                          lastResult.faces[0].liveness === "real"
                            ? "bg-blue-500/90 text-white border-blue-300" // Blue for real face detected
                            : "bg-red-500/90 text-white border-red-300" // Red for fake face
                        }`}
                      >
                        {lastResult.faces[0].liveness.toUpperCase()} -{" "}
                        {(lastResult.faces[0].confidence * 100).toFixed(1)}%
                      </div>
                    ) : (
                      <div className="bg-yellow-500/90 text-white px-3 py-1 rounded-lg text-sm font-medium backdrop-blur-md border border-yellow-300">
                        {lastResult.message || "No face detected"}
                      </div>
                    )
                  ) : (
                    <div className="bg-blue-500/90 text-white px-3 py-1 rounded-lg text-sm font-medium backdrop-blur-md border border-blue-300">
                      Ready to detect
                    </div>
                  )}

                  {/* Status Dot */}
                  <div
                    className={`w-6 h-6 rounded-full border-2 border-white ${
                      !selectedControlPoint
                        ? "bg-gray-500"
                        : apiCallStatus === "calling"
                        ? "bg-blue-500 animate-pulse"
                        : apiCallStatus === "success"
                        ? "bg-green-500" // Green only for access granted
                        : apiCallStatus === "denied"
                        ? "bg-red-500"
                        : lastResult?.faces && lastResult.faces.length > 0
                        ? "bg-blue-500" // Blue for face detected (real or fake)
                        : lastResult?.message &&
                          (lastResult.message.includes("too small") ||
                            lastResult.message.includes("come closer"))
                        ? "bg-yellow-500" // Yellow for face too small
                        : isApiBusyRef.current
                        ? "bg-yellow-500 animate-pulse"
                        : "bg-blue-500" // Blue for ready to detect and other states
                    }`}
                  />
                </div>

                {/* API Response Message at Bottom Center */}
                {apiResponseMessage && (
                  <div className="absolute bottom-6 left-1/2 transform -translate-x-1/2 z-20">
                    <div
                      className={`px-6 py-3 rounded-lg text-sm font-medium backdrop-blur-md border-2 max-w-md text-center ${
                        apiResponseMessage.type === "success"
                          ? "bg-green-500/90 text-white border-green-300"
                          : "bg-red-500/90 text-white border-red-300"
                      }`}
                    >
                      {apiResponseMessage.message}
                    </div>
                  </div>
                )}
              </div>
            </div>

            {/* Right Side - Control Panel */}
            <div className="flex flex-col gap-6 xl:min-w-[450px] xl:max-w-[500px] w-full xl:w-auto xl:self-center">
              {/* Control Point Selection */}
              <div className="p-6 bg-white backdrop-blur-sm rounded-xl shadow-xl border-2 border-white/30">
                <h3 className="text-lg font-semibold mb-4 text-gray-800 flex items-center gap-2">
                  <span className="w-2 h-2 bg-blue-500 rounded-full"></span>
                  Control Point
                </h3>
                {loadingControlPoint ? (
                  <div className="text-center text-gray-600 flex items-center justify-center gap-2">
                    <div className="w-4 h-4 border-2 border-blue-500 border-t-transparent rounded-full animate-spin"></div>
                    Loading...
                  </div>
                ) : availableControlPoints.length > 0 ? (
                  <div className="space-y-4">
                    {/* Show dropdown only if multiple control points */}
                    {availableControlPoints.length > 1 && (
                      <div className="space-y-2">
                        <div className="relative">
                          <select
                            className="w-full p-4 border-2 border-blue-200 rounded-xl bg-white text-gray-700 focus:border-blue-500 focus:ring-2 focus:ring-blue-200 appearance-none transition-all duration-200 shadow-sm hover:shadow-md hover:border-blue-300 font-medium"
                            value={selectedControlPoint?.id || ""}
                            onChange={async (e) => {
                              const selectedId = e.target.value;
                              const oldControlPoint = selectedControlPoint;
                              const userId = getUserIdFromToken();

                              if (!userId) {
                                toast.error(
                                  "User session expired. Please login again."
                                );
                                return;
                              }

                              if (selectedId) {
                                const selected = availableControlPoints.find(
                                  (cp) => cp.id === parseInt(selectedId)
                                );
                                if (selected) {
                                  setSelectedControlPoint(selected);

                                  // Log manual control point selection
                                  try {
                                    await logControlPointChangeService(
                                      userId,
                                      oldControlPoint?.id || null,
                                      selected.id
                                    );
                                    console.log(
                                      `Control point manually changed from ${
                                        oldControlPoint?.name || "none"
                                      } to ${selected.name}`
                                    );
                                    toast.success(
                                      `Switched to control point: ${selected.name}`
                                    );
                                  } catch (error) {
                                    console.warn(
                                      "Failed to log control point change:",
                                      error
                                    );
                                  }
                                }
                              } else {
                                setSelectedControlPoint(null);

                                // No logging for deselection as per requirement
                                if (oldControlPoint) {
                                  console.log(
                                    `Control point deselected from ${oldControlPoint.name} (no logging)`
                                  );
                                  toast.info(
                                    `Deselected from control point: ${oldControlPoint.name}`
                                  );
                                }
                              }
                            }}
                            style={{
                              borderRadius: "12px",
                            }}
                          >
                            <option
                              value=""
                              style={{
                                backgroundColor: "#f8fafc",
                                color: "#64748b",
                              }}
                            >
                              Choose a control point...
                            </option>
                            {availableControlPoints.map((cp) => (
                              <option
                                key={cp.id}
                                value={cp.id}
                                style={{
                                  backgroundColor: "#ffffff",
                                  color: "#374151",
                                  padding: "8px 12px",
                                }}
                              >
                                {cp.name} - {cp.location}
                              </option>
                            ))}
                          </select>
                          {/* Enhanced Dropdown arrow */}
                          <div className="absolute inset-y-0 right-0 flex items-center pr-4 pointer-events-none">
                            <svg
                              className="w-5 h-5 text-blue-500"
                              fill="none"
                              stroke="currentColor"
                              viewBox="0 0 24 24"
                            >
                              <path
                                strokeLinecap="round"
                                strokeLinejoin="round"
                                strokeWidth="2"
                                d="M19 9l-7 7-7-7"
                              />
                            </svg>
                          </div>
                        </div>
                      </div>
                    )}

                    {/* Selected Control Point Details */}
                    {selectedControlPoint && (
                      <div className="bg-gradient-to-r from-green-50 to-blue-50 p-6 rounded-xl border-2 border-green-200 shadow-md">
                        <div className="mb-4">
                          <h4 className="font-semibold text-gray-900 flex items-center gap-2">
                            <span className="w-2 h-2 bg-green-500 rounded-full animate-pulse"></span>
                            {selectedControlPoint.name}
                          </h4>
                        </div>
                        <p className="text-gray-700 text-sm mb-3 flex items-center gap-2 leading-relaxed">
                          <span className="text-blue-500">📍</span>
                          <span className="font-medium">Location:</span>
                          {selectedControlPoint.location}
                        </p>
                        <p className="text-gray-700 text-sm flex items-start gap-2 leading-relaxed">
                          <span className="text-blue-500 mt-0.5">📝</span>
                          <span className="leading-relaxed">
                            <span className="font-medium">Description:</span>{" "}
                            {selectedControlPoint.description}
                          </span>
                        </p>
                      </div>
                    )}
                  </div>
                ) : (
                  <div className="text-center text-amber-600 text-sm bg-amber-50 p-4 rounded-xl border-2 border-amber-200 shadow-md">
                    <div className="flex items-center justify-center gap-2 mb-2">
                      <span className="text-xl">⚠️</span>
                      <span className="font-medium">
                        No Control Points Available
                      </span>
                    </div>
                    <p className="text-xs text-amber-700">
                      Please contact administrator to assign control points.
                    </p>
                  </div>
                )}
              </div>

              {/* Access Direction & Detection Results */}
              <div className="p-6 bg-white backdrop-blur-sm rounded-xl shadow-xl border-2 border-white/30">
                <h3 className="text-lg font-semibold mb-4 text-gray-800 flex items-center gap-2">
                  <span className="w-2 h-2 bg-purple-500 rounded-full"></span>
                  Access Direction
                </h3>
                <div className="flex gap-3 mb-4">
                  <button
                    onClick={() => {
                      console.log(
                        "CHECK_IN button clicked, changing accessDirection from",
                        accessDirection,
                        "to",
                        AccessDirection.CHECK_IN
                      );
                      setAccessDirection(AccessDirection.CHECK_IN);
                    }}
                    className={`flex-1 flex items-center justify-center gap-3 p-4 rounded-xl border-2 transition-all duration-300 font-semibold text-sm hover:scale-105 hover:shadow-lg ${
                      accessDirection === AccessDirection.CHECK_IN
                        ? "border-green-600 bg-gradient-to-br from-green-500 to-green-600 text-white shadow-lg shadow-green-200"
                        : "border-gray-200 bg-white text-gray-600 hover:border-green-400 hover:bg-green-50"
                    }`}
                  >
                    <MdLogin className="w-6 h-6" />
                    <span>Check In</span>
                  </button>
                  <button
                    onClick={() => {
                      console.log(
                        "CHECK_OUT button clicked, changing accessDirection from",
                        accessDirection,
                        "to",
                        AccessDirection.CHECK_OUT
                      );
                      setAccessDirection(AccessDirection.CHECK_OUT);
                    }}
                    className={`flex-1 flex items-center justify-center gap-3 p-4 rounded-xl border-2 transition-all duration-300 font-semibold text-sm hover:scale-105 hover:shadow-lg ${
                      accessDirection === AccessDirection.CHECK_OUT
                        ? "border-red-600 bg-gradient-to-br from-red-500 to-red-600 text-white shadow-lg shadow-red-200"
                        : "border-gray-200 bg-white text-gray-600 hover:border-red-400 hover:bg-red-50"
                    }`}
                  >
                    <MdLogout className="w-6 h-6" />
                    <span>Check Out</span>
                  </button>
                </div>
                <div className="bg-white p-4 rounded-xl text-center shadow-md border border-gray-200">
                  <div className="text-xs text-gray-600 mb-1 font-medium">
                    Quick Toggle Shortcut
                  </div>
                  <div className="flex items-center justify-center gap-1">
                    <span className="text-xs text-gray-500">💡 Press</span>
                    <kbd className="px-2 py-1 bg-gray-100 border border-gray-300 rounded text-xs font-mono shadow-sm">
                      Ctrl
                    </kbd>
                    <span className="text-xs text-gray-500">+</span>
                    <kbd className="px-2 py-1 bg-gray-100 border border-gray-300 rounded text-xs font-mono shadow-sm">
                      Space
                    </kbd>
                    <span className="text-xs text-gray-500">to toggle</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default FaceDetection;
