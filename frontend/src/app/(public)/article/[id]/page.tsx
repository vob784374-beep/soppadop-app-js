'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { useParams } from 'next/navigation';
import { articleApi } from '@/lib/api';
import { Article } from '@/types/article';

export default function ArticlePage() {
  const params = useParams();
  const id = params?.id as string;
  
  const [article, setArticle] = useState<Article | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    
    articleApi.getById(parseInt(id))
      .then(res => {
        if (res.data.data) {
          setArticle(res.data.data);
        }
      })
      .catch(err => {
        console.error(err);
        setError('Article not found');
      })
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <div className="loading" style={{ textAlign: 'center', padding: '4rem' }}>Loading...</div>;
  
  if (error || !article) {
    return (
      <div style={{ textAlign: 'center', padding: '4rem' }}>
        <h1>Article not found</h1>
        <Link href="/articles" className="btn btn-primary" style={{ marginTop: '1rem' }}>
          Back to Articles
        </Link>
      </div>
    );
  }

  return (
    <div className="article-page" style={{ maxWidth: '800px', margin: '0 auto', padding: '2rem' }}>
      <Link href="/articles" style={{ color: '#3b82f6', textDecoration: 'none', marginBottom: '1rem', display: 'inline-block' }}>
        ← Back to Articles
      </Link>
      
      <article>
        {article.thumbnail && (
          <img 
            src={article.thumbnail} 
            alt={article.title}
            style={{
              width: '100%',
              maxHeight: '400px',
              objectFit: 'cover',
              borderRadius: '0.75rem',
              marginBottom: '2rem'
            }}
          />
        )}
        
        <h1 style={{ fontSize: '2.5rem', fontWeight: 'bold', marginBottom: '1rem', lineHeight: 1.2 }}>
          {article.title}
        </h1>
        
        <div style={{ display: 'flex', gap: '1rem', color: '#64748b', marginBottom: '2rem', flexWrap: 'wrap' }}>
          <span>By {article.author?.fullName || article.author?.username}</span>
          <span>•</span>
          <span>{new Date(article.createdAt).toLocaleDateString()}</span>
          {article.category && (
            <>
              <span>•</span>
              <Link href={`/articles?category=${article.category.slug}`} style={{ color: '#3b82f6' }}>
                {article.category.name}
              </Link>
            </>
          )}
          <span>•</span>
          <span>{article.viewCount} views</span>
        </div>
        
        {article.tags && article.tags.length > 0 && (
          <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '2rem', flexWrap: 'wrap' }}>
            {article.tags.map(tag => (
              <span key={tag.id} style={{
                padding: '0.25rem 0.75rem',
                background: '#f1f5f9',
                borderRadius: '1rem',
                fontSize: '0.875rem',
                color: '#475569'
              }}>
                {tag.name}
              </span>
            ))}
          </div>
        )}
        
        {article.summary && (
          <p style={{ fontSize: '1.25rem', color: '#475569', marginBottom: '2rem', fontStyle: 'italic' }}>
            {article.summary}
          </p>
        )}
        
        <div 
          className="article-content"
          style={{ lineHeight: 1.8, fontSize: '1.125rem' }}
          dangerouslySetInnerHTML={{ __html: article.content || '' }}
        />
      </article>
    </div>
  );
}