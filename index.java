package com.acadtrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;

@SpringBootApplication
@RestController
public class AcadTrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcadTrackApplication.class, args);
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String home() {
        return """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>AcadTrack</title>

<style>
* { box-sizing: border-box; }

body {
    margin: 0;
    font-family: Arial, sans-serif;
    background: #f1f5f9;
    color: #1e293b;
}

header {
    background: #173b72;
    color: white;
    padding: 20px;
    text-align: center;
}

main {
    max-width: 850px;
    margin: 30px auto;
    padding: 15px;
}

.card {
    background: white;
    padding: 22px;
    border-radius: 12px;
    margin-bottom: 20px;
    box-shadow: 0 3px 12px #00000010;
}

input, button {
    padding: 11px;
    margin: 6px 0;
    border-radius: 6px;
    border: 1px solid #cbd5e1;
    font-size: 15px;
}

input { width: 100%; }

button {
    background: #173b72;
    color: white;
    border: none;
    cursor: pointer;
}

button:hover { background: #24549a; }

table {
    width: 100%;
    border-collapse: collapse;
    margin-top: 15px;
}

th, td {
    border-bottom: 1px solid #e2e8f0;
    padding: 10px;
    text-align: left;
}

td input {
    min-width: 65px;
}

.summary {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
}

.summary div {
    flex: 1;
    min-width: 130px;
    background: #eaf1ff;
    padding: 15px;
    border-radius: 8px;
}

.hidden { display: none; }

.message { color: #b91c1c; }

@media (max-width: 600px) {
    main { margin: 10px auto; }
    table { font-size: 13px; }
    th, td { padding: 5px; }
}
</style>
</head>

<body>

<header>
    <h1>AcadTrack</h1>
    <p>Student Academic Performance Management System</p>
</header>

<main>

<section id="auth" class="card">
    <h2>Student Login</h2>

    <input id="name" placeholder="Student name">
    <input id="email" type="email" placeholder="Email address">
    <input id="password" type="password" placeholder="Password">

    <button onclick="register()">Register</button>
    <button onclick="login()">Login</button>

    <p id="authMessage" class="message"></p>
    <p>New student? Enter your details and click Register.</p>
</section>

<section id="dashboard" class="hidden">

    <div class="card">
        <h2 id="welcome">Dashboard</h2>
        <button onclick="logout()">Logout</button>
    </div>

    <div class="card">
        <h3>Academic Summary</h3>

        <div class="summary">
            <div>
                <b>Subjects</b>
                <h2 id="subjectCount">0</h2>
            </div>

            <div>
                <b>Total Marks</b>
                <h2 id="totalMarks">0 / 0</h2>
            </div>

            <div>
                <b>Percentage</b>
                <h2 id="percentage">0%</h2>
            </div>

            <div>
                <b>Grade</b>
                <h2 id="grade">-</h2>
            </div>
        </div>
    </div>

    <div class="card">
        <h3>Add Subject</h3>

        <input id="subjectName" placeholder="Subject name">
        <button onclick="addSubject()">Add Subject</button>
    </div>

    <div class="card">
        <h3>Enter / Update Marks</h3>

        <p>
            Enter obtained marks and maximum marks for each subject.
            You can configure the maximum marks.
        </p>

        <table>
            <thead>
                <tr>
                    <th>Subject</th>
                    <th>Obtained</th>
                    <th>Maximum</th>
                    <th>Action</th>
                </tr>
            </thead>

            <tbody id="marksTable"></tbody>
        </table>

        <button onclick="saveMarks()">Save Marks</button>
        <p id="saveMessage"></p>
    </div>

    <div class="card">
        <h3>Subject Performance</h3>
        <div id="performance"></div>
    </div>

</section>
</main>

<script>
let currentEmail = "";

function getStudents() {
    return JSON.parse(localStorage.getItem("acadtrack_students") || "{}");
}

function register() {
    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim().toLowerCase();
    const password = document.getElementById("password").value;

    if (!name || !email || !password) {
        showAuthMessage("Please fill all fields.");
        return;
    }

    const students = getStudents();

    if (students[email]) {
        showAuthMessage("Account already exists. Please login.");
        return;
    }

    students[email] = {
        name: name,
        password: password,
        subjects: []
    };

    localStorage.setItem("acadtrack_students", JSON.stringify(students));

    showAuthMessage("Registration successful. Please login.");
}

function login() {
    const email = document.getElementById("email").value.trim().toLowerCase();
    const password = document.getElementById("password").value;
    const students = getStudents();

    if (!students[email] || students[email].password !== password) {
        showAuthMessage("Invalid email or password.");
        return;
    }

    currentEmail = email;

    document.getElementById("auth").classList.add("hidden");
    document.getElementById("dashboard").classList.remove("hidden");

    document.getElementById("welcome").textContent =
        "Welcome, " + students[email].name;

    renderDashboard();
}

function logout() {
    currentEmail = "";
    document.getElementById("auth").classList.remove("hidden");
    document.getElementById("dashboard").classList.add("hidden");
}

function showAuthMessage(message) {
    document.getElementById("authMessage").textContent = message;
}

function currentStudent() {
    const students = getStudents();
    return students[currentEmail];
}

function addSubject() {
    const subjectName = document.getElementById("subjectName").value.trim();

    if (!subjectName) {
        alert("Enter a subject name.");
        return;
    }

    const student = currentStudent();

    student.subjects.push({
        name: subjectName,
        obtained: 0,
        maximum: 100
    });

    saveStudents();
    document.getElementById("subjectName").value = "";
    renderDashboard();
}

function renderDashboard() {
    const student = currentStudent();
    const table = document.getElementById("marksTable");

    table.innerHTML = "";

    student.subjects.forEach((subject, index) => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHTML(subject.name)}</td>
            <td>
                <input type="number" min="0"
                    value="${subject.obtained}"
                    id="obtained${index}">
            </td>
            <td>
                <input type="number" min="1"
                    value="${subject.maximum}"
                    id="maximum${index}">
            </td>
            <td>
                <button onclick="deleteSubject(${index})">Delete</button>
            </td>
        `;

        table.appendChild(row);
    });

    calculateSummary();
}

function saveMarks() {
    const student = currentStudent();

    for (let i = 0; i < student.subjects.length; i++) {
        const obtained = Number(document.getElementById("obtained" + i).value);
        const maximum = Number(document.getElementById("maximum" + i).value);

        if (
            !Number.isFinite(obtained) ||
            !Number.isFinite(maximum) ||
            maximum <= 0 ||
            obtained < 0 ||
            obtained > maximum
        ) {
            alert("Please enter valid marks. Obtained marks cannot exceed maximum marks.");
            return;
        }

        student.subjects[i].obtained = obtained;
        student.subjects[i].maximum = maximum;
    }

    saveStudents();
    renderDashboard();

    document.getElementById("saveMessage").textContent =
        "Marks saved successfully!";
}

function deleteSubject(index) {
    if (!confirm("Delete this subject?")) return;

    const student = currentStudent();
    student.subjects.splice(index, 1);

    saveStudents();
    renderDashboard();
}

function calculateSummary() {
    const student = currentStudent();

    let obtainedTotal = 0;
    let maximumTotal = 0;

    student.subjects.forEach(subject => {
        obtainedTotal += Number(subject.obtained);
        maximumTotal += Number(subject.maximum);
    });

    const percentage = maximumTotal > 0
        ? (obtainedTotal / maximumTotal) * 100
        : 0;

    document.getElementById("subjectCount").textContent =
        student.subjects.length;

    document.getElementById("totalMarks").textContent =
        obtainedTotal + " / " + maximumTotal;

    document.getElementById("percentage").textContent =
        percentage.toFixed(2) + "%";

    document.getElementById("grade").textContent =
        getGrade(percentage);

    const performance = document.getElementById("performance");
    performance.innerHTML = "";

    student.subjects.forEach(subject => {
        const percent = subject.maximum > 0
            ? (subject.obtained / subject.maximum) * 100
            : 0;

        const item = document.createElement("p");
        item.textContent =
            subject.name + ": " + percent.toFixed(2) + "%";

        performance.appendChild(item);
    });
}

function getGrade(percentage) {
    if (percentage >= 90) return "A+";
    if (percentage >= 80) return "A";
    if (percentage >= 70) return "B";
    if (percentage >= 60) return "C";
    if (percentage >= 50) return "D";
    if (percentage >= 40) return "E";
    return "F";
}

function saveStudents() {
    const students = getStudents();
    students[currentEmail] = currentStudent();

    localStorage.setItem("acadtrack_students", JSON.stringify(students));
}

function escapeHTML(text) {
    return String(text).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}
</script>

</body>
</html>
""";
    }
}
