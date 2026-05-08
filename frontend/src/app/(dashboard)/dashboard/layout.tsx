import Link from 'next/link';
import { useAuth } from '@/lib/auth-context';

export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const { user, logout } = useAuth();

  return (
    <div style={{ display: 'flex', minHeight: '100vh' }}>
      <aside style={{
        width: '250px',
        background: '#1e293b',
        color: 'white',
        padding: '1.5rem',
      }}>
        <h2 style={{ fontSize: '1.25rem', fontWeight: 'bold', marginBottom: '2rem' }}>
          CMS Dashboard
        </h2>
        
        <nav style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
          <Link href="/dashboard" style={{ padding: '0.75rem', borderRadius: '0.5rem' }}>
            Dashboard
          </Link>
          <Link href="/dashboard/articles" style={{ padding: '0.75rem', borderRadius: '0.5rem' }}>
            Articles
          </Link>
          <Link href="/dashboard/categories" style={{ padding: '0.75rem', borderRadius: '0.5rem' }}>
            Categories
          </Link>
          <Link href="/dashboard/tags" style={{ padding: '0.75rem', borderRadius: '0.5rem' }}>
            Tags
          </Link>
        </nav>
        
        <div style={{ marginTop: 'auto', paddingTop: '2rem' }}>
          <p style={{ marginBottom: '0.5rem', fontSize: '0.875rem' }}>{user?.username}</p>
          <button onClick={logout} className="btn btn-outline" style={{ color: 'white', borderColor: '#475569' }}>
            Logout
          </button>
        </div>
      </aside>
      
      <main style={{ flex: 1, padding: '2rem', background: '#f8fafc' }}>
        {children}
      </main>
    </div>
  );
}