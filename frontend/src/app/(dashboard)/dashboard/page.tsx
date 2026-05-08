'use client';

import { useEffect, useState } from 'react';
import { dashboardApi } from '@/lib/api';

interface Stats {
  totalArticles: number;
  publishedArticles: number;
  draftArticles: number;
  archivedArticles: number;
  totalCategories: number;
  totalTags: number;
  totalUsers: number;
}

export default function DashboardPage() {
  const [stats, setStats] = useState<Stats | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    dashboardApi.getStats()
      .then(res => setStats(res.data.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div>Loading...</div>;

  return (
    <div>
      <h1 style={{ fontSize: '1.5rem', fontWeight: 'bold', marginBottom: '1.5rem' }}>Dashboard</h1>
      
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem' }}>
        <div className="card">
          <p style={{ color: '#64748b', fontSize: '0.875rem' }}>Total Articles</p>
          <p style={{ fontSize: '2rem', fontWeight: 'bold' }}>{stats?.totalArticles}</p>
        </div>
        
        <div className="card">
          <p style={{ color: '#64748b', fontSize: '0.875rem' }}>Published</p>
          <p style={{ fontSize: '2rem', fontWeight: 'bold', color: '#22c55e' }}>{stats?.publishedArticles}</p>
        </div>
        
        <div className="card">
          <p style={{ color: '#64748b', fontSize: '0.875rem' }}>Drafts</p>
          <p style={{ fontSize: '2rem', fontWeight: 'bold', color: '#f59e0b' }}>{stats?.draftArticles}</p>
        </div>
        
        <div className="card">
          <p style={{ color: '#64748b', fontSize: '0.875rem' }}>Categories</p>
          <p style={{ fontSize: '2rem', fontWeight: 'bold' }}>{stats?.totalCategories}</p>
        </div>
        
        <div className="card">
          <p style={{ color: '#64748b', fontSize: '0.875rem' }}>Tags</p>
          <p style={{ fontSize: '2rem', fontWeight: 'bold' }}>{stats?.totalTags}</p>
        </div>
        
        <div className="card">
          <p style={{ color: '#64748b', fontSize: '0.875rem' }}>Users</p>
          <p style={{ fontSize: '2rem', fontWeight: 'bold' }}>{stats?.totalUsers}</p>
        </div>
      </div>
    </div>
  );
}