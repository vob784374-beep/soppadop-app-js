'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { useSearchParams } from 'next/navigation';
import { articleApi, categoryApi } from '@/lib/api';
import { ArticleListItem } from '@/types/article';

interface Category {
  id: number;
  name: string;
  slug: string;
}

export default function ArticlesPage() {
  const searchParams = useSearchParams();
  const categorySlug = searchParams.get('category');
  
  const [articles, setArticles] = useState<ArticleListItem[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    categoryApi.getAll()
      .then(res => {
        if (res.data.data) {
          setCategories(res.data.data);
        }
      })
      .catch(console.error);
  }, []);

  useEffect(() => {
    setLoading(true);
    const apiCall = categorySlug 
      ? articleApi.getByCategorySlug(categorySlug, page)
      : articleApi.getPublished(page);
    
    apiCall
      .then(res => {
        if (res.data.data && res.data.data.content) {
          setArticles(res.data.data.content);
          setTotalPages(res.data.data.totalPages);
        }
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, [page, categorySlug]);

  if (loading) return <div className="loading">Loading...</div>;

  return (
    <div className="articles-page" style={{ maxWidth: '1200px', margin: '0 auto', padding: '2rem' }}>
      <h1 style={{ fontSize: '2rem', marginBottom: '2rem' }}>
        {categorySlug ? `Articles in ${categories.find(c => c.slug === categorySlug)?.name || categorySlug}` : 'All Articles'}
      </h1>

      <div style={{ display: 'flex', gap: '1rem', marginBottom: '2rem', flexWrap: 'wrap' }}>
        <Link 
          href="/articles" 
          style={{
            padding: '0.5rem 1rem',
            borderRadius: '0.25rem',
            textDecoration: 'none',
            background: !categorySlug ? '#3b82f6' : '#e2e8f0',
            color: !categorySlug ? 'white' : 'inherit'
          }}
        >
          All
        </Link>
        {categories.map(cat => (
          <Link
            key={cat.id}
            href={`/articles?category=${cat.slug}`}
            style={{
              padding: '0.5rem 1rem',
              borderRadius: '0.25rem',
              textDecoration: 'none',
              background: categorySlug === cat.slug ? '#3b82f6' : '#e2e8f0',
              color: categorySlug === cat.slug ? 'white' : 'inherit'
            }}
          >
            {cat.name}
          </Link>
        ))}
      </div>

      {articles.length === 0 ? (
        <p style={{ textAlign: 'center', color: '#64748b' }}>No articles found</p>
      ) : (
        <div style={{ display: 'grid', gap: '1.5rem' }}>
          {articles.map(article => (
            <article key={article.id} style={{
              display: 'flex',
              gap: '1.5rem',
              padding: '1.5rem',
              border: '1px solid #e2e8f0',
              borderRadius: '0.75rem',
              background: 'white'
            }}>
              {article.thumbnail && (
                <img 
                  src={article.thumbnail} 
                  alt={article.title}
                  style={{
                    width: '200px',
                    height: '150px',
                    objectFit: 'cover',
                    borderRadius: '0.5rem'
                  }}
                />
              )}
              <div style={{ flex: 1 }}>
                <Link href={`/article/${article.id}`} style={{ textDecoration: 'none' }}>
                  <h2 style={{ fontSize: '1.5rem', fontWeight: 'bold', color: '#1e293b', marginBottom: '0.5rem' }}>
                    {article.title}
                  </h2>
                </Link>
                {article.summary && (
                  <p style={{ color: '#64748b', marginBottom: '1rem' }}>
                    {article.summary}
                  </p>
                )}
                <div style={{ display: 'flex', gap: '1rem', fontSize: '0.875rem', color: '#94a3b8' }}>
                  <span>{article.authorName}</span>
                  <span>{article.categoryName && `• ${article.categoryName}`}</span>
                  <span>• {new Date(article.createdAt).toLocaleDateString()}</span>
                  <span>• {article.viewCount} views</span>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}

      {totalPages > 1 && (
        <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '2rem' }}>
          {Array.from({ length: totalPages }, (_, i) => (
            <button
              key={i}
              onClick={() => setPage(i)}
              style={{
                padding: '0.5rem 1rem',
                border: '1px solid #e2e8f0',
                background: page === i ? '#3b82f6' : 'white',
                color: page === i ? 'white' : 'inherit',
                borderRadius: '0.25rem',
                cursor: 'pointer'
              }}
            >
              {i + 1}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}