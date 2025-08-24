import { secure } from "@/utils/secure";
import withSuspense from "@/utils/withSuspense";
import { lazy } from "react";

const SecurityGuardLayout = lazy(
  () => import("@/layout/SecurityGuardLayout/SecurityGuardLayout")
);
const FaceDetection = lazy(() => import("@/components/Package/FaceDetection"));

export const securityGuardRouter = [
  {
    path: "/security-guard",
    element: secure(SecurityGuardLayout, [
      "ROLE_SECURITY_GUARD",
      "SECURITY_GUARD",
    ]),
    children: [
      {
        path: "face-detection",
        element: withSuspense(FaceDetection),
      },
    ],
  },
];
