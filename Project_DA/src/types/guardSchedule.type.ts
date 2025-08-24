export interface IGuardSchedule {
  id: string;
  guardId: number;
  guardName: string;
  controlPointId: number;
  controlPointName: string;
  dayOfWeek: string;
  startTime: string;
  endTime: string;
  effectiveFrom: string;
  effectiveTo: string;
}

export interface IGuardScheduleResponse {
  statusCode: number;
  timestamp: string;
  message: string;
  success: boolean;
  data: IGuardSchedule[];
}

export interface ISecurityGuard {
  id: number;
  fullName: string;
  identifierCode: string;
  phone: string;
  email: string | null;
  isActive: boolean;
  registerDate: string;
  createdAt: string;
  updatedAt: string;
  hasAccount: boolean;
  username: string | null;
  managedControlPoints: IManagedControlPoint[];
  currentControlPointName: string | null;
  currentControlPointId: number | null;
  customerPackageId: number;
  customerPackageName: string;
  faceImageUrl: string;
  faceId: string;
}

export interface IManagedControlPoint {
  id: number;
  name: string;
  location: string;
  description: string;
  customerPackageID: number;
}

export interface ISecurityGuardsResponse {
  statusCode: number;
  timestamp: string;
  message: string;
  success: boolean;
  data: {
    content: ISecurityGuard[];
    pageable: {
      pageNumber: number;
      pageSize: number;
      sort: unknown[];
      offset: number;
      paged: boolean;
      unpaged: boolean;
    };
    last: boolean;
    totalElements: number;
    totalPages: number;
    first: boolean;
    numberOfElements: number;
    size: number;
    number: number;
    sort: unknown[];
    empty: boolean;
  };
}

export interface IDaySchedule {
  dayOfWeek: string;
  startTime: string;
  endTime: string;
}

export interface ICreateGuardScheduleRequest {
  guardId: number;
  controlPointId: number;
  daySchedules: IDaySchedule[];
  effectiveFrom: string;
  effectiveTo: string;
}
