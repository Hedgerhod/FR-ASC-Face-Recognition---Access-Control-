import { useState, useEffect } from "react";
import { handleCheckProfileCompletenessService } from "@/service/Auth/auth.service";
import { toast } from "react-toastify";

export const useProfileCompleteness = () => {
  const [isComplete, setIsComplete] = useState<boolean | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const checkProfileCompleteness = async () => {
    setIsLoading(true);
    setError(null);

    try {
      const result = await handleCheckProfileCompletenessService();
      result.match({
        ok: (data) => {
          setIsComplete(data);
          setIsLoading(false);
        },
        err: (error) => {
          setError(
            error.general?.[0] || "Failed to check profile completeness"
          );
          setIsLoading(false);
          toast.error("Failed to check profile completeness");
        },
      });
    } catch {
      setError("An error occurred while checking profile completeness");
      setIsLoading(false);
      toast.error("An error occurred while checking profile completeness");
    }
  };

  useEffect(() => {
    checkProfileCompleteness();
  }, []);

  return {
    isComplete,
    isLoading,
    error,
    checkProfileCompleteness,
  };
};
