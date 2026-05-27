import TopNav from './TopNav'

export default function AppLayout({ children }) {
  return (
    <div className="app-root">
      <TopNav />
      <main className="app-main">{children}</main>
    </div>
  )
}

