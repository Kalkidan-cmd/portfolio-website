import { useMemo, useState } from 'react';
import {
  HashRouter,
  Navigate,
  NavLink,
  Route,
  Routes,
  useLocation,
  useNavigate,
} from 'react-router-dom';
import './App.css';

const blankStudent = {
  studentId: '',
  name: '',
  email: '',
  phone: '',
  department: '',
  gender: '',
};

const initialStudents = [
  {
    studentId: 'SMS-1001',
    name: 'Amina Yusuf',
    email: 'amina.yusuf@example.com',
    phone: '+254 712 000 101',
    department: 'Computer Science',
    gender: 'Female',
  },
  {
    studentId: 'SMS-1002',
    name: 'Brian Otieno',
    email: 'brian.otieno@example.com',
    phone: '+254 712 000 102',
    department: 'Business Administration',
    gender: 'Male',
  },
  {
    studentId: 'SMS-1003',
    name: 'Grace Njeri',
    email: 'grace.njeri@example.com',
    phone: '+254 712 000 103',
    department: 'Information Technology',
    gender: 'Female',
  },
];

const initialCourses = [
  {
    id: 'CRS-101',
    name: 'Database Systems',
    department: 'Computer Science',
    instructor: 'Dr. Mwangi',
    students: ['SMS-1001', 'SMS-1003'],
  },
  {
    id: 'CRS-204',
    name: 'Business Communication',
    department: 'Business Administration',
    instructor: 'Ms. Chebet',
    students: ['SMS-1002'],
  },
];

const initialAttendance = [
  {
    id: 1,
    date: '2026-05-05',
    studentId: 'SMS-1001',
    courseId: 'CRS-101',
    status: 'Present',
  },
  {
    id: 2,
    date: '2026-05-05',
    studentId: 'SMS-1002',
    courseId: 'CRS-204',
    status: 'Late',
  },
];

const initialResults = [
  {
    id: 1,
    studentId: 'SMS-1001',
    courseId: 'CRS-101',
    marks: 86,
  },
  {
    id: 2,
    studentId: 'SMS-1002',
    courseId: 'CRS-204',
    marks: 74,
  },
];

const navItems = [
  { id: 'dashboard', label: 'Dashboard', icon: 'D', path: '/dashboard' },
  { id: 'students', label: 'Students', icon: 'S', path: '/students' },
  { id: 'courses', label: 'Courses', icon: 'C', path: '/courses' },
  { id: 'attendance', label: 'Attendance', icon: 'A', path: '/attendance' },
  { id: 'results', label: 'Results', icon: 'R', path: '/results' },
];

function App() {
  return (
    <HashRouter>
      <StudentManagementApp />
    </HashRouter>
  );
}

function StudentManagementApp() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [login, setLogin] = useState({ username: '', password: '' });
  const [loginError, setLoginError] = useState('');
  const [students, setStudents] = useState(initialStudents);
  const [courses, setCourses] = useState(initialCourses);
  const [attendance, setAttendance] = useState(initialAttendance);
  const [results, setResults] = useState(initialResults);
  const [studentForm, setStudentForm] = useState(blankStudent);
  const [editingStudentId, setEditingStudentId] = useState(null);
  const [studentNotice, setStudentNotice] = useState('');
  const [courseForm, setCourseForm] = useState({
    id: '',
    name: '',
    department: '',
    instructor: '',
    studentId: '',
  });
  const [attendanceForm, setAttendanceForm] = useState({
    date: new Date().toISOString().slice(0, 10),
    studentId: '',
    courseId: '',
    status: 'Present',
  });
  const [resultForm, setResultForm] = useState({
    studentId: '',
    courseId: '',
    marks: '',
  });
  const navigate = useNavigate();
  const location = useLocation();
  const activePage = location.pathname.replace('/', '') || 'dashboard';

  const assignedCount = useMemo(
    () => courses.reduce((total, course) => total + course.students.length, 0),
    [courses]
  );

  const latestResults = useMemo(
    () =>
      results.map((result) => ({
        ...result,
        studentName: getStudentName(students, result.studentId),
        courseName: getCourseName(courses, result.courseId),
        grade: calculateGrade(Number(result.marks)),
      })),
    [results, students, courses]
  );

  const handleLogin = (event) => {
    event.preventDefault();

    if (!login.username.trim() || !login.password.trim()) {
      setLoginError('Username and password are required.');
      return;
    }

    if (login.password.length < 6) {
      setLoginError('Password must be at least 6 characters.');
      return;
    }

    setLoginError('');
    setIsAuthenticated(true);
    navigate('/dashboard');
  };

  const handleLogout = () => {
    setIsAuthenticated(false);
    setLogin({ username: '', password: '' });
    navigate('/login');
  };

  const saveStudent = (event) => {
    event.preventDefault();
    const required = ['studentId', 'name', 'email', 'phone', 'department', 'gender'];
    const hasEmptyField = required.some((field) => !studentForm[field].trim());

    if (hasEmptyField) {
      setStudentNotice('Please complete every student field.');
      return;
    }

    const duplicate = students.some(
      (student) =>
        student.studentId === studentForm.studentId &&
        student.studentId !== editingStudentId
    );

    if (duplicate) {
      setStudentNotice('A student with that ID already exists.');
      return;
    }

    if (editingStudentId) {
      setStudents((current) =>
        current.map((student) =>
          student.studentId === editingStudentId ? studentForm : student
        )
      );
      setCourses((current) =>
        current.map((course) => ({
          ...course,
          students: course.students.map((id) =>
            id === editingStudentId ? studentForm.studentId : id
          ),
        }))
      );
      setAttendance((current) =>
        current.map((record) =>
          record.studentId === editingStudentId
            ? { ...record, studentId: studentForm.studentId }
            : record
        )
      );
      setResults((current) =>
        current.map((record) =>
          record.studentId === editingStudentId
            ? { ...record, studentId: studentForm.studentId }
            : record
        )
      );
      setStudentNotice('Student updated successfully.');
    } else {
      setStudents((current) => [...current, studentForm]);
      setStudentNotice('Student added successfully.');
    }

    setStudentForm(blankStudent);
    setEditingStudentId(null);
  };

  const editStudent = (student) => {
    setStudentForm(student);
    setEditingStudentId(student.studentId);
    setStudentNotice('Editing selected student.');
  };

  const deleteStudent = (studentId) => {
    setStudents((current) => current.filter((student) => student.studentId !== studentId));
    setCourses((current) =>
      current.map((course) => ({
        ...course,
        students: course.students.filter((id) => id !== studentId),
      }))
    );
    setAttendance((current) => current.filter((record) => record.studentId !== studentId));
    setResults((current) => current.filter((record) => record.studentId !== studentId));
    setStudentNotice('Student deleted.');
  };

  const cancelStudentEdit = () => {
    setStudentForm(blankStudent);
    setEditingStudentId(null);
    setStudentNotice('');
  };

  const addCourse = (event) => {
    event.preventDefault();

    if (!courseForm.id || !courseForm.name || !courseForm.department || !courseForm.instructor) {
      return;
    }

    const exists = courses.some((course) => course.id === courseForm.id);
    if (exists) {
      return;
    }

    const selectedStudent = courseForm.studentId ? [courseForm.studentId] : [];
    setCourses((current) => [
      ...current,
      {
        id: courseForm.id,
        name: courseForm.name,
        department: courseForm.department,
        instructor: courseForm.instructor,
        students: selectedStudent,
      },
    ]);
    setCourseForm({ id: '', name: '', department: '', instructor: '', studentId: '' });
  };

  const assignCourse = (courseId, studentId) => {
    if (!studentId) {
      return;
    }

    setCourses((current) =>
      current.map((course) =>
        course.id === courseId && !course.students.includes(studentId)
          ? { ...course, students: [...course.students, studentId] }
          : course
      )
    );
  };

  const markAttendance = (event) => {
    event.preventDefault();

    if (!attendanceForm.date || !attendanceForm.studentId || !attendanceForm.courseId) {
      return;
    }

    setAttendance((current) => [
      {
        id: Date.now(),
        ...attendanceForm,
      },
      ...current,
    ]);
  };

  const addResult = (event) => {
    event.preventDefault();
    const marks = Number(resultForm.marks);

    if (!resultForm.studentId || !resultForm.courseId || Number.isNaN(marks)) {
      return;
    }

    setResults((current) => [
      {
        id: Date.now(),
        studentId: resultForm.studentId,
        courseId: resultForm.courseId,
        marks,
      },
      ...current,
    ]);
    setResultForm({ studentId: '', courseId: '', marks: '' });
  };

  if (!isAuthenticated) {
    return (
      <Routes>
        <Route
          path="/login"
          element={
            <LoginPage
              login={login}
              setLogin={setLogin}
              loginError={loginError}
              handleLogin={handleLogin}
            />
          }
        />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">SMS</span>
          <div>
            <strong>StudentHub</strong>
            <small>Frontend Portal</small>
          </div>
        </div>

        <nav className="nav-list" aria-label="Main navigation">
          {navItems.map((item) => (
            <NavLink
              key={item.id}
              className={({ isActive }) => (isActive ? 'nav-button active' : 'nav-button')}
              to={item.path}
            >
              <span>{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div>
            <p className="eyebrow">Academic Administration</p>
            <h1>{pageTitle(activePage)}</h1>
          </div>
          <button className="ghost-button" type="button" onClick={handleLogout}>
            Logout
          </button>
        </header>

        <Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/login" element={<Navigate to="/dashboard" replace />} />
          <Route
            path="/dashboard"
            element={
              <Dashboard
                students={students}
                courses={courses}
                assignedCount={assignedCount}
                attendance={attendance}
                results={latestResults}
              />
            }
          />
          <Route
            path="/students"
            element={
              <StudentsPage
                studentForm={studentForm}
                setStudentForm={setStudentForm}
                editingStudentId={editingStudentId}
                saveStudent={saveStudent}
                cancelStudentEdit={cancelStudentEdit}
                students={students}
                editStudent={editStudent}
                deleteStudent={deleteStudent}
                notice={studentNotice}
              />
            }
          />
          <Route
            path="/courses"
            element={
              <CoursesPage
                courses={courses}
                students={students}
                courseForm={courseForm}
                setCourseForm={setCourseForm}
                addCourse={addCourse}
                assignCourse={assignCourse}
              />
            }
          />
          <Route
            path="/attendance"
            element={
              <AttendancePage
                attendance={attendance}
                attendanceForm={attendanceForm}
                setAttendanceForm={setAttendanceForm}
                markAttendance={markAttendance}
                students={students}
                courses={courses}
              />
            }
          />
          <Route
            path="/results"
            element={
              <ResultsPage
                results={latestResults}
                resultForm={resultForm}
                setResultForm={setResultForm}
                addResult={addResult}
                students={students}
                courses={courses}
              />
            }
          />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </div>
    </div>
  );
}

function LoginPage({ login, setLogin, loginError, handleLogin }) {
  return (
    <main className="login-page">
      <section className="login-panel" aria-label="Login">
        <div>
          <p className="eyebrow">Student Management System</p>
          <h1>Welcome back</h1>
          <p className="muted">
            Sign in as an administrator or teacher to manage students, courses,
            attendance, and academic results.
          </p>
        </div>

        <form className="form-grid" onSubmit={handleLogin}>
          <label>
            Username
            <input
              type="text"
              value={login.username}
              onChange={(event) =>
                setLogin((current) => ({ ...current, username: event.target.value }))
              }
              placeholder="admin"
            />
          </label>

          <label>
            Password
            <input
              type="password"
              value={login.password}
              onChange={(event) =>
                setLogin((current) => ({ ...current, password: event.target.value }))
              }
              placeholder="At least 6 characters"
            />
          </label>

          {loginError && <p className="error-message">{loginError}</p>}

          <button className="primary-button" type="submit">
            Login
          </button>
        </form>
      </section>
    </main>
  );
}

function Dashboard({ students, courses, assignedCount, attendance, results }) {
  return (
    <section className="content-stack">
      <div className="stats-grid">
        <StatCard label="Total Students" value={students.length} detail="Active records" />
        <StatCard label="Total Courses" value={courses.length} detail="Available units" />
        <StatCard label="Course Assignments" value={assignedCount} detail="Student enrollments" />
        <StatCard label="Attendance Entries" value={attendance.length} detail="Marked sessions" />
      </div>

      <div className="overview-grid">
        <section className="panel">
          <div className="panel-header">
            <h2>Recent Students</h2>
            <span>{students.length} records</span>
          </div>
          <div className="compact-list">
            {students.slice(0, 4).map((student) => (
              <article key={student.studentId} className="compact-item">
                <strong>{student.name}</strong>
                <span>
                  {student.studentId} | {student.department}
                </span>
              </article>
            ))}
          </div>
        </section>

        <section className="panel">
          <div className="panel-header">
            <h2>Result Overview</h2>
            <span>Latest grades</span>
          </div>
          <div className="compact-list">
            {results.slice(0, 4).map((result) => (
              <article key={result.id} className="compact-item result-row">
                <div>
                  <strong>{result.studentName}</strong>
                  <span>{result.courseName}</span>
                </div>
                <b>{result.grade}</b>
              </article>
            ))}
          </div>
        </section>
      </div>
    </section>
  );
}

function StatCard({ label, value, detail }) {
  return (
    <article className="stat-card">
      <span>{label}</span>
      <strong>{value}</strong>
      <small>{detail}</small>
    </article>
  );
}

function StudentsPage({
  studentForm,
  setStudentForm,
  editingStudentId,
  saveStudent,
  cancelStudentEdit,
  students,
  editStudent,
  deleteStudent,
  notice,
}) {
  return (
    <section className="content-stack">
      <section className="panel">
        <div className="panel-header">
          <h2>{editingStudentId ? 'Edit Student' : 'Add Student'}</h2>
          {notice && <span>{notice}</span>}
        </div>
        <form className="student-form" onSubmit={saveStudent}>
          <InputField
            label="Student ID"
            value={studentForm.studentId}
            onChange={(value) => setStudentForm((current) => ({ ...current, studentId: value }))}
          />
          <InputField
            label="Name"
            value={studentForm.name}
            onChange={(value) => setStudentForm((current) => ({ ...current, name: value }))}
          />
          <InputField
            label="Email"
            type="email"
            value={studentForm.email}
            onChange={(value) => setStudentForm((current) => ({ ...current, email: value }))}
          />
          <InputField
            label="Phone"
            value={studentForm.phone}
            onChange={(value) => setStudentForm((current) => ({ ...current, phone: value }))}
          />
          <SelectField
            label="Department"
            value={studentForm.department}
            onChange={(value) => setStudentForm((current) => ({ ...current, department: value }))}
            options={[
              'Computer Science',
              'Information Technology',
              'Business Administration',
              'Education',
              'Engineering',
            ]}
          />
          <SelectField
            label="Gender"
            value={studentForm.gender}
            onChange={(value) => setStudentForm((current) => ({ ...current, gender: value }))}
            options={['Female', 'Male', 'Other']}
          />
          <div className="form-actions">
            <button className="primary-button" type="submit">
              {editingStudentId ? 'Save Changes' : 'Add Student'}
            </button>
            {editingStudentId && (
              <button className="ghost-button" type="button" onClick={cancelStudentEdit}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </section>

      <section className="panel">
        <div className="panel-header">
          <h2>Student List</h2>
          <span>{students.length} students</span>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Department</th>
                <th>Gender</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {students.map((student) => (
                <tr key={student.studentId}>
                  <td>{student.studentId}</td>
                  <td>{student.name}</td>
                  <td>{student.email}</td>
                  <td>{student.phone}</td>
                  <td>{student.department}</td>
                  <td>{student.gender}</td>
                  <td>
                    <div className="table-actions">
                      <button type="button" onClick={() => editStudent(student)}>
                        Edit
                      </button>
                      <button type="button" onClick={() => deleteStudent(student.studentId)}>
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </section>
  );
}

function CoursesPage({ courses, students, courseForm, setCourseForm, addCourse, assignCourse }) {
  const [selectedAssignments, setSelectedAssignments] = useState({});

  return (
    <section className="content-stack">
      <section className="panel">
        <div className="panel-header">
          <h2>Add Course</h2>
          <span>Assign a student now or later</span>
        </div>
        <form className="student-form" onSubmit={addCourse}>
          <InputField
            label="Course ID"
            value={courseForm.id}
            onChange={(value) => setCourseForm((current) => ({ ...current, id: value }))}
          />
          <InputField
            label="Course Name"
            value={courseForm.name}
            onChange={(value) => setCourseForm((current) => ({ ...current, name: value }))}
          />
          <InputField
            label="Department"
            value={courseForm.department}
            onChange={(value) => setCourseForm((current) => ({ ...current, department: value }))}
          />
          <InputField
            label="Instructor"
            value={courseForm.instructor}
            onChange={(value) => setCourseForm((current) => ({ ...current, instructor: value }))}
          />
          <SelectField
            label="Assign Student"
            value={courseForm.studentId}
            onChange={(value) => setCourseForm((current) => ({ ...current, studentId: value }))}
            options={students.map((student) => student.studentId)}
            placeholder="Optional"
          />
          <div className="form-actions">
            <button className="primary-button" type="submit">
              Add Course
            </button>
          </div>
        </form>
      </section>

      <section className="course-grid">
        {courses.map((course) => (
          <article className="panel course-card" key={course.id}>
            <div className="panel-header">
              <div>
                <h2>{course.name}</h2>
                <p>{course.id}</p>
              </div>
              <span>{course.students.length} students</span>
            </div>
            <p>
              <strong>Department:</strong> {course.department}
            </p>
            <p>
              <strong>Instructor:</strong> {course.instructor}
            </p>
            <div className="assigned-list">
              {course.students.length ? (
                course.students.map((id) => <span key={id}>{getStudentName(students, id)}</span>)
              ) : (
                <span>No students assigned</span>
              )}
            </div>
            <div className="assign-row">
              <select
                value={selectedAssignments[course.id] || ''}
                onChange={(event) =>
                  setSelectedAssignments((current) => ({
                    ...current,
                    [course.id]: event.target.value,
                  }))
                }
              >
                <option value="">Choose student</option>
                {students.map((student) => (
                  <option key={student.studentId} value={student.studentId}>
                    {student.name}
                  </option>
                ))}
              </select>
              <button
                type="button"
                onClick={() => assignCourse(course.id, selectedAssignments[course.id])}
              >
                Assign
              </button>
            </div>
          </article>
        ))}
      </section>
    </section>
  );
}

function AttendancePage({
  attendance,
  attendanceForm,
  setAttendanceForm,
  markAttendance,
  students,
  courses,
}) {
  return (
    <section className="content-stack">
      <section className="panel">
        <div className="panel-header">
          <h2>Mark Attendance</h2>
          <span>Present, absent, late, or excused</span>
        </div>
        <form className="student-form" onSubmit={markAttendance}>
          <InputField
            label="Date"
            type="date"
            value={attendanceForm.date}
            onChange={(value) => setAttendanceForm((current) => ({ ...current, date: value }))}
          />
          <SelectField
            label="Student"
            value={attendanceForm.studentId}
            onChange={(value) =>
              setAttendanceForm((current) => ({ ...current, studentId: value }))
            }
            options={students.map((student) => student.studentId)}
          />
          <SelectField
            label="Course"
            value={attendanceForm.courseId}
            onChange={(value) =>
              setAttendanceForm((current) => ({ ...current, courseId: value }))
            }
            options={courses.map((course) => course.id)}
          />
          <SelectField
            label="Status"
            value={attendanceForm.status}
            onChange={(value) => setAttendanceForm((current) => ({ ...current, status: value }))}
            options={['Present', 'Absent', 'Late', 'Excused']}
          />
          <div className="form-actions">
            <button className="primary-button" type="submit">
              Save Attendance
            </button>
          </div>
        </form>
      </section>

      <DataTable
        title="Attendance List"
        columns={['Date', 'Student', 'Course', 'Status']}
        rows={attendance.map((record) => [
          record.date,
          getStudentName(students, record.studentId),
          getCourseName(courses, record.courseId),
          record.status,
        ])}
      />
    </section>
  );
}

function ResultsPage({ results, resultForm, setResultForm, addResult, students, courses }) {
  return (
    <section className="content-stack">
      <section className="panel">
        <div className="panel-header">
          <h2>Add Marks</h2>
          <span>Grades calculate automatically</span>
        </div>
        <form className="student-form" onSubmit={addResult}>
          <SelectField
            label="Student"
            value={resultForm.studentId}
            onChange={(value) => setResultForm((current) => ({ ...current, studentId: value }))}
            options={students.map((student) => student.studentId)}
          />
          <SelectField
            label="Course"
            value={resultForm.courseId}
            onChange={(value) => setResultForm((current) => ({ ...current, courseId: value }))}
            options={courses.map((course) => course.id)}
          />
          <InputField
            label="Marks"
            type="number"
            value={resultForm.marks}
            onChange={(value) => setResultForm((current) => ({ ...current, marks: value }))}
          />
          <div className="form-actions">
            <button className="primary-button" type="submit">
              Add Result
            </button>
          </div>
        </form>
      </section>

      <DataTable
        title="Result List"
        columns={['Student', 'Course', 'Marks', 'Grade']}
        rows={results.map((result) => [
          result.studentName,
          result.courseName,
          result.marks,
          result.grade,
        ])}
      />
    </section>
  );
}

function DataTable({ title, columns, rows }) {
  return (
    <section className="panel">
      <div className="panel-header">
        <h2>{title}</h2>
        <span>{rows.length} entries</span>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              {columns.map((column) => (
                <th key={column}>{column}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={`${title}-${index}`}>
                {row.map((cell, cellIndex) => (
                  <td key={`${title}-${index}-${cellIndex}`}>{cell}</td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

function InputField({ label, value, onChange, type = 'text' }) {
  return (
    <label>
      {label}
      <input type={type} value={value} onChange={(event) => onChange(event.target.value)} />
    </label>
  );
}

function SelectField({ label, value, onChange, options, placeholder = 'Select option' }) {
  return (
    <label>
      {label}
      <select value={value} onChange={(event) => onChange(event.target.value)}>
        <option value="">{placeholder}</option>
        {options.map((option) => (
          <option key={option} value={option}>
            {option}
          </option>
        ))}
      </select>
    </label>
  );
}

function pageTitle(page) {
  const titles = {
    dashboard: 'Dashboard',
    students: 'Student Management',
    courses: 'Course Management',
    attendance: 'Attendance',
    results: 'Result Management',
  };

  return titles[page] || 'Dashboard';
}

function calculateGrade(marks) {
  if (marks >= 80) return 'A';
  if (marks >= 70) return 'B';
  if (marks >= 60) return 'C';
  if (marks >= 50) return 'D';
  return 'E';
}

function getStudentName(students, studentId) {
  return students.find((student) => student.studentId === studentId)?.name || studentId;
}

function getCourseName(courses, courseId) {
  return courses.find((course) => course.id === courseId)?.name || courseId;
}

export default App;
