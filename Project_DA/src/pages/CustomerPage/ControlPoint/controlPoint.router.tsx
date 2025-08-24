import ControlPointDetailsPage from "./ControlPointDetailsPage";

const controlPointRoutes = [
  {
    path: "/customer/control-point/:customerPackageId/:id",
    element: <ControlPointDetailsPage />,
  },
];

export default controlPointRoutes;
