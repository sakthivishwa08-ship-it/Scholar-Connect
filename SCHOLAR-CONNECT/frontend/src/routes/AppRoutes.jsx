import { Routes, Route, Navigate } from 'react-router-dom'
import PublicLayout from '../layouts/PublicLayout'
import StudentLayout from '../layouts/StudentLayout'
import AdminLayout from '../layouts/AdminLayout'
import { ProtectedRoute } from './ProtectedRoute'
import Home from '../pages/public/Home'
import { LoginSelection, StudentLogin, StudentSignup, AdminLogin, AdminSignup, ForgotPassword, ResetPassword, VerifyEmail } from '../pages/auth/AuthPages'
import { StudentDashboard, Profile, Explore, Favourites, Eligibility, Recommended, Applications, Tracking, Notifications, Help, Settings } from '../pages/student/StudentPages'
import ScholarshipDetails from '../pages/student/ScholarshipDetails'
import ApplyScholarship from '../pages/student/ApplyScholarship'
import StudentFeedback from '../pages/student/StudentFeedback'
import { AdminDashboard, ManageStudents, ManageScholarships, AddScholarship, ManageApplications, Criteria, Reports, AdminNotifications, AdminSettings } from '../pages/admin/AdminPages'
import AdminDiscovery from '../pages/admin/AdminDiscovery'
import AdminFeedback from '../pages/admin/AdminFeedback'

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/" element={<Home />} />
        <Route path="/about" element={<Home />} />
        <Route path="/contact" element={<Home />} />
      </Route>
      <Route path="/login" element={<LoginSelection />} />
      <Route path="/student/login" element={<StudentLogin />} />
      <Route path="/signup" element={<StudentSignup />} />
      <Route path="/admin/login" element={<AdminLogin />} />
      <Route path="/admin/signup" element={<AdminSignup />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route path="/reset-password" element={<ResetPassword />} />
      <Route path="/verify-email" element={<VerifyEmail />} />

      <Route element={<ProtectedRoute role="student" />}>
        <Route element={<StudentLayout />}>
          <Route path="/student" element={<StudentDashboard />} />
          <Route path="/student/profile" element={<Profile />} />
          <Route path="/student/explore" element={<Explore />} />
          <Route path="/student/scholarships/:id" element={<ScholarshipDetails />} />
          <Route path="/student/apply/:scholarshipId" element={<ApplyScholarship />} />
          <Route path="/student/favourites" element={<Favourites />} />
          <Route path="/student/eligibility" element={<Eligibility />} />
          <Route path="/student/recommended" element={<Recommended />} />
          <Route path="/student/applications" element={<Applications />} />
          <Route path="/student/tracking" element={<Tracking />} />
          <Route path="/student/notifications" element={<Notifications />} />
          <Route path="/student/feedback" element={<StudentFeedback />} />
          <Route path="/student/help" element={<Help />} />
          <Route path="/student/settings" element={<Settings />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute role="admin" />}>
        <Route element={<AdminLayout />}>
          <Route path="/admin" element={<AdminDashboard />} />
          <Route path="/admin/students" element={<ManageStudents />} />
          <Route path="/admin/scholarships" element={<ManageScholarships />} />
          <Route path="/admin/scholarships/add" element={<AddScholarship />} />
          <Route path="/admin/discovery" element={<AdminDiscovery />} />
          <Route path="/admin/applications" element={<ManageApplications />} />
          <Route path="/admin/feedback" element={<AdminFeedback />} />
          <Route path="/admin/criteria" element={<Criteria />} />
          <Route path="/admin/reports" element={<Reports />} />
          <Route path="/admin/notifications" element={<AdminNotifications />} />
          <Route path="/admin/settings" element={<AdminSettings />} />
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
