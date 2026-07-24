import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { BookDetail, BookSummary, Difficulty } from '../models/book.model';

export interface BookSearchFilters {
  search?: string;
  category?: string;
  difficulty?: Difficulty;
  author?: string;
}

@Injectable({ providedIn: 'root' })
export class BookService {
  private readonly http = inject(HttpClient);

  list(filters: BookSearchFilters = {}): Observable<BookSummary[]> {
    let params = new HttpParams();
    if (filters.search) params = params.set('search', filters.search);
    if (filters.category) params = params.set('category', filters.category);
    if (filters.difficulty) params = params.set('difficulty', filters.difficulty);
    if (filters.author) params = params.set('author', filters.author);
    return this.http.get<BookSummary[]>(`${API_BASE_URL}/books`, { params });
  }

  getDetail(bookId: string): Observable<BookDetail> {
    return this.http.get<BookDetail>(`${API_BASE_URL}/books/${bookId}`);
  }

  addCategory(bookId: string, category: string): Observable<BookDetail> {
    return this.http.post<BookDetail>(`${API_BASE_URL}/books/${bookId}/categories`, { category });
  }

  removeCategory(bookId: string, category: string): Observable<BookDetail> {
    return this.http.delete<BookDetail>(`${API_BASE_URL}/books/${bookId}/categories/${category}`);
  }
}
