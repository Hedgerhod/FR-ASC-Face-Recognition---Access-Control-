package vn.edu.fpt.authorization.annotations;

/**
 * Types of relationships between users and resources
 */
public enum ResourceRelation {
  OWNER, // User owns the resource
  MANAGER, // User manages the resource
  MEMBER, // User is a member of the resource
  ASSIGNED, // User is assigned to the resource
  ACCESSIBLE, // User has access to the resource
  VIEWER, // User can view the resource
}
