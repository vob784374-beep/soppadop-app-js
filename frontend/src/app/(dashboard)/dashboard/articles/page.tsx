'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { articleApi } from '@/lib/api';
import { ArticleListItem } from '@/types/article';

export default function ArticlesPage() {
  const [articles, setArticles] = useState<ArticleListItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    articleApi.getAll()
      .then(res => setArticles(res.data.data.content))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div>Loading...</div>;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1.5rem' }}>
        <h1 style={{ fontSize: '1.5rem', fontWeight: 'bold' }}>Articles</h1>
        <Link href="/dashboard/articles/new" className="btn btn-primary">
          New Article
        </Link>
      </div>
      
      <div className="card" style={{ padding: 0 }}>
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr style={{ borderBottom: '1px solid #e2e8f0' }}>
              <th style={{ padding: '1rem', textAlign: 'left' }}>Title</th>
              <th style={{ padding: '1rem', textAlign: 'left' }}>Author</th>
              <th style={{ padding: '1rem', textAlign: 'left' }}>Status</th>
              <th style={{ padding: '1rem', textAlign: 'left' }}>Views</th>
              <th style={{ padding: '1rem', textAlign: 'left' }}>Date</th>
            </tr>
          </thead>
          <tbody>
            {articles.map(article => (
              <tr key={article.id} style={{ borderBottom: '1px solid #e2e8f0' }}>
                <td style={{ padding: '1rem' }}>
                  <Link href={`/dashboard/articles/${article.id}`} style={{ color: '#3b82f6' }}>
                    {article.title}
                  </Link>
                </td>
                <td style={{ padding: '1rem' }}>{article.authorName}</td>
                <td style={{ padding: '1rem' }}>
                  <span style={{
                    padding: '0.25rem 0.5rem',
                    borderRadius: '0.25rem',
                    fontSize: '0.75rem',
                    background: article.status === 'PUBLISHED' ? '#dcfce7' : '#fef3c7',
                    color: article.status === 'PUBLISHED' ? '#16a34a' : '#d97706'
                  }}>
                    {article.status}
                  </span>
                </td>
                <td style={{ padding: '1rem' }}>{article.viewCount}</td>
                <td style={{ padding: '1rem' }}>{new Date(article.createdAt).toLocaleDateString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}