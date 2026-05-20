export interface Book {
  id: number;
  title: string;
  author: string;
  isbn: string;
  category?: string;
  totalCopies: number;
  availableCopies: number;
  shelfLocation?: string;
  createdAt: string;
  updatedAt: string;
}

/** Shape sent on POST/PUT. Mirrors backend BookRequest. */
export interface BookRequest {
  title: string;
  author: string;
  isbn: string;
  category?: string | null;
  totalCopies: number;
  availableCopies: number;
  shelfLocation?: string | null;
}
