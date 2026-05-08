export interface AuthorInfo {
  id: number;
  username: string;
  fullName: string;
  avatar: string;
}

export interface CategoryInfo {
  id: number;
  name: string;
  slug: string;
}

export interface TagInfo {
  id: number;
  name: string;
  slug: string;
}

export type ArticleStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';

export interface Article {
  id: number;
  title: string;
  content: string;
  summary: string;
  thumbnail: string;
  status: ArticleStatus;
  viewCount: number;
  author: AuthorInfo;
  category: CategoryInfo | null;
  tags: TagInfo[];
  createdAt: string;
  updatedAt: string;
  publishedAt: string | null;
}

export interface ArticleListItem {
  id: number;
  title: string;
  summary: string;
  thumbnail: string;
  status: ArticleStatus;
  viewCount: number;
  authorName: string;
  categoryName: string | null;
  createdAt: string;
}

export interface ArticleRequest {
  title: string;
  content: string;
  summary?: string;
  thumbnail?: string;
  status?: ArticleStatus;
  categoryId?: number;
  tagIds?: number[];
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface ContentType {
  id: number;
  slug: string;
  title: string;
  body: string;
  summary: string;
  thumbnail: string;
  contentType: string;
  status: string;
  viewCount: number;
  author: AuthorInfo;
  category: CategoryInfo | null;
  tags: TagInfo[];
  createdAt: string;
  updatedAt: string;
  publishedAt: string | null;
}

export interface ContentListItem {
  id: number;
  slug: string;
  title: string;
  summary: string;
  thumbnail: string;
  status: string;
  viewCount: number;
  authorName: string;
  categoryName: string | null;
  createdAt: string;
}