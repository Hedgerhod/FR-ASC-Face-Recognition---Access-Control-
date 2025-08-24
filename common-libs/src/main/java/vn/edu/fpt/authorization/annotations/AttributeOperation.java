package vn.edu.fpt.authorization.annotations;

/**
 * Operations for attribute-based comparisons
 */
public enum AttributeOperation {
  EQUALS,
  NOT_EQUALS,
  IN,
  NOT_IN,
  CONTAINS,
  STARTS_WITH,
  ENDS_WITH,
  GREATER_THAN,
  LESS_THAN,
  IS_NULL,
  IS_NOT_NULL
}
