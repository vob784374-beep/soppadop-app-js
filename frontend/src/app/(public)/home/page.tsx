'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { articleApi, categoryApi } from '@/lib/api';

interface Category {
  id: number;
  name: string;
  slug: string;
  description: string;
  icon: string;
}

export default function HomePage() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    categoryApi.getAll()
      .then(res => {
        if (res.data.data) {
          setCategories(res.data.data);
        }
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loading">Loading...</div>;

  return (
    <div className="public-home">
      <section className="hero" style={{
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        color: 'white',
        padding: '4rem 2rem',
        textAlign: 'center'
      }}>
        <h1 style={{ fontSize: '2.5rem', marginBottom: '1rem' }}>
          Welcome to Our Content Platform
        </h1>
        <p style={{ fontSize: '1.25rem', opacity: 0.9 }}>
          Explore articles, topics, and latest content
        </p>
        <Link href="/articles" className="btn" style={{
          display: 'inline-block',
          marginTop: '1.5rem',
          padding: '0.75rem 2rem',
          background: 'white',
          color: '#667eea',
          borderRadius: '0.5rem',
          textDecoration: 'none',
          fontWeight: 'bold'
        }}>
          Browse All Articles
        </Link>
      </section>

      <section className="topics" style={{ padding: '3rem 2rem', maxWidth: '1200px', margin: '0 auto' }}>
        <h2 style={{ fontSize: '2rem', marginBottom: '2rem', textAlign: 'center' }}>Topics</h2>
        
        {categories.length === 0 ? (
          <p style={{ textAlign: 'center', color: '#666' }}>No topics available</p>
        ) : (
          <div style={{ 
            display: 'grid', 
            gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))',
            gap: '1.5rem'
          }}>
            {categories.map(category => (
              <Link 
                key={category.id} 
                href={`/articles?category=${category.slug}`}
                style={{
                  display: 'block',
                  padding: '1.5rem',
                  border: '1px solid #e2e8f0',
                  borderRadius: '0.75rem',
                  textDecoration: 'none',
                  color: 'inherit',
                  transition: 'all 0.2s',
                  background: 'white'
                }}
              >
                {category.icon && (
                  <div style={{ fontSize: '2rem', marginBottom: '0.5rem' }}>{category.icon}</div>
                )}
                <h3 style={{ fontSize: '1.25rem', fontWeight: 'bold', marginBottom: '0.5rem' }}>
                  {category.name}
                </h3>
                {category.description && (
                  <p style={{ color: '#64748b', fontSize: '0.875rem' }}>
                    {category.description}
                  </p>
                )}
              </Link>
            ))}
          </div>
        )}
      </section>

      <section className="recent-articles" style={{ 
        padding: '3rem 2rem', 
        background: '#f8fafc',
        marginTop: '2rem'
      }}>
        <div style={{ maxWidth: '1200px', margin: '0 auto' }}>
          <h2 style={{ fontSize: '2rem', marginBottom: '2rem', textAlign: 'center' }}>Latest Articles</h2>
          <div style={{ textAlign: 'center' }}>
            <Link href="/articles" className="btn btn-primary">
              View All Articles
            </Link>
          </div>
        </div>
      </section>
    </div>
  );
}