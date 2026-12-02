<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pure JS Data Table</title>
    <style>
        /* --- GLOBAL STYLES --- */
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
            margin: 0;
            padding: 20px;
            background-color: #f5f7fa;
            color: #333;
            display: flex;
            justify-content: center;
            align-items: flex-start;
            min-height: 100vh;
        }

        .container {
            width: 100%;
            max-width: 900px;
            margin: 0 auto;
        }

        h1 {
            text-align: center;
            color: #1a237e;
            margin-bottom: 25px;
            font-size: 1.8rem;
        }

        /* --- CARD/TABLE CONTAINER STYLES --- */
        .card {
            background-color: #ffffff;
            border-radius: 12px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            overflow: hidden; 
        }

        /* --- TABLE WRAPPER FOR HORIZONTAL SCROLLING --- */
        .table-wrapper {
            overflow-x: auto; /* Allows horizontal scrolling if the table is wider than its container */
        }

        /* --- TABLE STYLES --- */
        .data-table {
            width: 100%;
            min-width: 600px; /* Ensures table retains width if content is small */
            border-collapse: collapse;
        }

        .data-table th, .data-table td {
            padding: 12px 18px;
            text-align: left;
            border-bottom: 1px solid #e0e0e0;
            white-space: nowrap; /* Prevents cell content from wrapping */
        }

        .data-table thead th {
            background-color: #e8eaf6; /* Light indigo header */
            color: #1a237e;
            font-weight: bold;
            font-size: 0.9rem;
            text-transform: uppercase;
        }

        .data-table tbody tr:nth-child(even) {
            background-color: #fcfdff;
        }

        .data-table tbody tr:hover {
            background-color: #f0f4f8;
            transition: background-color 0.3s ease;
        }

        /* --- STATUS BADGES --- */
        .status-badge {
            display: inline-block;
            padding: 4px 8px;
            border-radius: 15px;
            font-size: 0.75rem;
            font-weight: 600;
            text-transform: capitalize;
        }

        .status-badge.completed { background-color: #e8f5e9; color: #388e3c; }
        .status-badge.progress { background-color: #fffde7; color: #fbc02d; }
        .status-badge.pending { background-color: #e3f2fd; color: #1e88e5; }
        .status-badge.blocked { background-color: #ffebee; color: #d32f2f; }

        /* --- JAVASCRIPT CONTROLLED HIDING --- */
        .row-hidden {
            display: none;
        }

        /* --- SEE MORE BUTTON STYLES --- */
        .footer {
            padding: 15px;
            text-align: center;
            border-top: 1px solid #e0e0e0;
            background-color: #f9f9f9;
        }

        .see-more-btn {
            background-color: #3f51b5; /* Indigo */
            color: white;
            border: none;
            padding: 10px 25px;
            border-radius: 20px;
            cursor: pointer;
            font-size: 1rem;
            font-weight: 500;
            transition: background-color 0.2s ease, transform 0.1s ease;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
        }

        .see-more-btn:hover {
            background-color: #303f9f;
        }

        .see-more-btn:active {
            transform: scale(0.98);
        }
    </style>
</head>
<body>

    <div class="container">
        <h1>Project Tasks Summary</h1>
        <div class="card">
            <div class="table-wrapper">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Project</th>
                            <th>Status</th>
                            <th>Lead</th>
                            <th>Due Date</th>
                        </tr>
                    </thead>
                    <tbody id="tableBody">
                        <!-- Rows 1-3 (Visible Initially) -->
                        <tr>
                            <td>Q3 Marketing Campaign</td>
                            <td><span class="status-badge completed">Completed</span></td>
                            <td>Alice Johnson</td>
                            <td>2025-09-30</td>
                        </tr>
                        <tr>
                            <td>API Refactoring V2</td>
                            <td><span class="status-badge progress">In Progress</span></td>
                            <td>Bob Smith</td>
                            <td>2025-11-15</td>
                        </tr>
                        <tr>
                            <td>New Feature: Dark Mode</td>
                            <td><span class="status-badge pending">Review Pending</span></td>
                            <td>Charlie Brown</td>
                            <td>2025-10-28</td>
                        </tr>

                        <!-- Rows 4+ (Hidden Initially) -->
                        <tr>
                            <td>Database Migration</td>
                            <td><span class="status-badge progress">In Progress</span></td>
                            <td>Diana Prince</td>
                            <td>2025-12-01</td>
                        </tr>
                        <tr>
                            <td>Mobile App Redesign</td>
                            <td><span class="status-badge blocked">Blocked</span></td>
                            <td>Eve Adams</td>
                            <td>2026-01-20</td>
                        </tr>
                        <tr>
                            <td>Vendor Audit Checklist</td>
                            <td><span class="status-badge completed">Completed</span></td>
                            <td>Frank White</td>
                            <td>2025-08-01</td>
                        </tr>
                        <tr>
                            <td>Internal Documentation Hub</td>
                            <td><span class="status-badge pending">Planning</span></td>
                            <td>Grace Hall</td>
                            <td>2026-03-15</td>
                        </tr>
                    </tbody>
                </table>
            </div>
            
            <div class="footer" id="footerSection">
                <button id="seeMoreButton" class="see-more-btn">
                    See More...
                </button>
            </div>
        </div>
    </div>

    <script>
        /**
         * Pure JavaScript implementation to hide rows and attach the 'See More' functionality.
         */
        document.addEventListener('DOMContentLoaded', () => {
            const tableBody = document.getElementById('tableBody');
            const seeMoreButton = document.getElementById('seeMoreButton');
            const footerSection = document.getElementById('footerSection');
            const rows = tableBody.getElementsByTagName('tr');
            const initialVisibleCount = 3;

            // 1. Hide rows beyond the initial count (i.e., rows 4, 5, 6, ...)
            for (let i = initialVisibleCount; i < rows.length; i++) {
                // Apply the 'row-hidden' CSS class, which sets display: none
                rows[i].classList.add('row-hidden');
            }

            // 2. Define the action when the button is clicked
            const toggleRows = () => {
                // Iterate through all rows starting from the fourth one (index 3)
                for (let i = initialVisibleCount; i < rows.length; i++) {
                    // Remove the hiding class to reveal the row
                    rows[i].classList.remove('row-hidden');
                }

                // Hide the button container itself after expansion
                footerSection.style.display = 'none';
            };

            // 3. Attach the event listener to the button
            if (seeMoreButton) {
                seeMoreButton.addEventListener('click', toggleRows);
            }

            // 4. If there are no hidden rows, hide the button immediately
            if (rows.length <= initialVisibleCount) {
                 footerSection.style.display = 'none';
            }
        });
    </script>

</body>
</html>