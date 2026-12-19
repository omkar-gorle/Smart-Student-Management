import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { BrowserRouter, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { LayoutDashboard, Users, GraduationCap, Building2, BookOpen, ClipboardCheck, Bell, LogOut } from 'lucide-react'
import axios from 'axios'
import './index.css'

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1' })

type User = { id:number; username:string; email:string; role:'ADMIN'|'TEACHER'|'STUDENT' }

function Login({onLogin}:{onLogin:(u:User,t:string)=>void}) {
  const [username,setUsername]=useState('')
  const [password,setPassword]=useState('')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(false)
  const navigate=useNavigate()
  async function submit(e:FormEvent) {
    e.preventDefault(); setLoading(true); setError('')
    try {
      const {data}=await api.post('/auth/login',{username,password})
      localStorage.setItem('unimanage_token',data.token)
      localStorage.setItem('unimanage_user',JSON.stringify(data.user))
      api.defaults.headers.common.Authorization=`Bearer ${data.token}`
      onLogin(data.user,data.token); navigate('/dashboard')
    } catch(e:any) { setError(e?.response?.data?.error || 'Login failed') }
    finally { setLoading(false) }
  }
  return <main className="login-page"><section className="login-card"><div className="brand"><GraduationCap/><span>UniManage</span></div><h1>Welcome back</h1><p>Sign in to your academic workspace.</p><form onSubmit={submit}>
    <label>Username or email<input value={username} onChange={e=>setUsername(e.target.value)} required /></label>
    <label>Password<input type="password" value={password} onChange={e=>setPassword(e.target.value)} required /></label>
    {error && <div className="error">{error}</div>}<button disabled={loading}>{loading?'Signing in…':'Sign in'}</button>
  </form></section></main>
}

function Shell({user,onLogout}:{user:User,onLogout:()=>void}) {
  const [mobile,setMobile]=useState(false)
  const items = [
    {label:'Dashboard',icon:LayoutDashboard,to:'/dashboard',roles:['ADMIN','TEACHER','STUDENT']},
    {label:'Students',icon:Users,to:'/students',roles:['ADMIN','TEACHER']},
    {label:'Teachers',icon:Users,to:'/teachers',roles:['ADMIN']},
    {label:'Departments',icon:Building2,to:'/departments',roles:['ADMIN']},
    {label:'Courses',icon:BookOpen,to:'/courses',roles:['ADMIN','TEACHER','STUDENT']},
    {label:'Attendance',icon:ClipboardCheck,to:'/attendance',roles:['ADMIN','TEACHER','STUDENT']},
    {label:'Announcements',icon:Bell,to:'/announcements',roles:['ADMIN','TEACHER','STUDENT']}
  ].filter(i=>i.roles.includes(user.role))
  return <div className="app-shell"><aside className={mobile?'open':''}><div className="brand"><GraduationCap/><span>UniManage</span></div>
    <nav>{items.map(i=>{const Icon=i.icon;return <a key={i.label} href={i.to}><Icon/><span>{i.label}</span></a>})}</nav>
    <button className="logout" onClick={onLogout}><LogOut/>Logout</button></aside>
    <main className="workspace"><header><button className="menu" onClick={()=>setMobile(!mobile)}>Menu</button><div><strong>{user.username}</strong><small>{user.role}</small></div></header>
      <Routes>
        <Route path="/dashboard" element={<Dashboard role={user.role}/>} />
        <Route path="/courses" element={<Courses/>}/>
        <Route path="/students" element={<GenericList title="Students" endpoint="/admin/students"/>}/>
        <Route path="/teachers" element={<GenericList title="Teachers" endpoint="/admin/teachers"/>}/>
        <Route path="/departments" element={<GenericList title="Departments" endpoint="/admin/departments"/>}/>
        <Route path="/attendance" element={<GenericList title="Attendance" endpoint="/admin/attendance"/>}/>
        <Route path="/announcements" element={<Announcements/>}/>
        <Route path="*" element={<Navigate to="/dashboard"/>}/>
      </Routes>
    </main></div>
}

function Dashboard({role}:{role:string}) {
  const [data,setData]=useState<any>(null); const [error,setError]=useState('')
  useEffect(()=>{api.get(role==='ADMIN'?'/admin/dashboard':role==='TEACHER'?'/teachers/me':'/students/me').then(r=>setData(r.data)).catch(e=>setError(e?.response?.data?.error||'Unable to load dashboard'))},[role])
  if(error)return <div className="error">{error}</div>
  if(!data)return <div className="loading">Loading dashboard…</div>
  if(role==='ADMIN')return <section><h1>Admin dashboard</h1><div className="metrics">{[['Students',data.students],['Teachers',data.teachers],['Departments',data.departments],['Courses',data.courses],['Enrollments',data.activeEnrollments]].map(([k,v])=><article key={k as string}><span>{k}</span><strong>{v as number}</strong></article>)}</div></section>
  return <section><h1>{role==='TEACHER'?'Teacher':'Student'} dashboard</h1><div className="panel"><h2>Academic overview</h2><p>Welcome to your UniManage workspace. Use the navigation to view your academic information.</p><pre>{JSON.stringify(data,null,2)}</pre></div></section>
}

function Courses(){const [rows,setRows]=useState<any[]>([]);const [error,setError]=useState('')
  useEffect(()=>{api.get('/courses').then(r=>setRows(r.data)).catch(e=>setError(e?.response?.data?.error||'Unable to load courses'))},[])
  return <section><h1>Courses</h1>{error&&<div className="error">{error}</div>}<div className="table-wrap"><table><thead><tr><th>Code</th><th>Name</th><th>Department</th><th>Credits</th><th>Semester</th><th>Status</th></tr></thead><tbody>{rows.map(r=><tr key={r.id}><td>{r.code}</td><td>{r.name}</td><td>{r.departmentName}</td><td>{r.credits}</td><td>{r.semester}</td><td><span className="status">{r.status}</span></td></tr>)}</tbody></table>{rows.length===0&&!error&&<p className="empty">No courses found.</p>}</div></section>}

function GenericList({title,endpoint}:{title:string,endpoint:string}){const [rows,setRows]=useState<any[]>([]);const [error,setError]=useState('')
  useEffect(()=>{api.get(endpoint).then(r=>setRows(Array.isArray(r.data)?r.data:r.data.content||[])).catch(e=>setError(e?.response?.data?.error||`Unable to load ${title.toLowerCase()}`))},[endpoint,title])
  const keys=rows[0]?Object.keys(rows[0]).slice(0,7):[]
  return <section><h1>{title}</h1>{error&&<div className="error">{error}</div>}<div className="table-wrap"><table><thead><tr>{keys.map(k=><th key={k}>{k}</th>)}</tr></thead><tbody>{rows.map((r,i)=><tr key={r.id||i}>{keys.map(k=><td key={k}>{String(r[k]??'—')}</td>)}</tr>)}</tbody></table>{rows.length===0&&!error&&<p className="empty">No records found.</p>}</div></section>}

function Announcements(){const [rows,setRows]=useState<any[]>([]);useEffect(()=>{api.get('/announcements').then(r=>setRows(r.data)).catch(()=>setRows([]))},[])
  return <section><h1>Announcements</h1><div className="cards">{rows.map(r=><article className="panel" key={r.id}><h2>{r.title}</h2><p>{r.content}</p></article>)}</div>{rows.length===0&&<p className="empty">No announcements.</p>}</section>}

export default function App() {
  const saved=localStorage.getItem('unimanage_user')
  const [user,setUser]=useState<User|null>(saved?JSON.parse(saved):null)
  useEffect(()=>{const t=localStorage.getItem('unimanage_token');if(t)api.defaults.headers.common.Authorization=`Bearer ${t}`},[])
  function logout(){localStorage.removeItem('unimanage_token');localStorage.removeItem('unimanage_user');delete api.defaults.headers.common.Authorization;setUser(null)}
  return <BrowserRouter>{!user?<Routes><Route path="*" element={<Login onLogin={u=>setUser(u)}/>}/></Routes>:<Shell user={user} onLogout={logout}/>}</BrowserRouter>
}
