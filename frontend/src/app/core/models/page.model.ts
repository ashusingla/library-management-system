/**
 * Shape returned by paged list endpoints. Matches backend PagedResponse.
 * Kept in `core/models` because every feature service consumes it.
 */
export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

/** Standard error envelope returned by GlobalExceptionHandler. */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Array<{ field: string; message: string }>;
}
