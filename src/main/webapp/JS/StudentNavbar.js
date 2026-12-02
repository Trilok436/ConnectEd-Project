
async function showSuggestions(text) {
    let suggestionBox = document.getElementById('suggestion-box');

    // Clear suggestions if the input is empty
    if (text.length === 0) {
        suggestionBox.innerHTML = "";
        return;
    }

    try {
        // 1. Send the text to your new servlet
        //    Make sure the URL is correct!
        let response = await fetch(APP_CONTEXT + '/TeacherSuggestServlet?query=' + text);
        
        // 2. Get the list of names (as JSON) from the servlet
		let teachers = await response.json(); 

		        let html = "";
		        for (let teacher of teachers) {
		            //
		            // --- THIS IS THE KEY CHANGE ---
		            //
		            // Create a link to a new servlet (TeacherProfileServlet)
		            // and pass the teacher's ID in the URL
		            //
		            html += `<a href="${APP_CONTEXT}/TeacherProfileServlet?id=${teacher.id}">
		                        ${teacher.name}
		                    </a>`;
        }

        suggestionBox.innerHTML = html;
        
    } catch (error) {
        console.error("Error fetching suggestions:", error);
        suggestionBox.innerHTML = "";
    }
}

// This function is called when a user clicks on a suggestion
function selectTeacher(name) {
    // Put the selected name into the search box
    document.getElementById('search-input').value = name;
    
    // Clear the suggestion box
    document.getElementById('suggestion-box').innerHTML = "";
    
    // Optional: You could also submit the form right away
    // document.getElementById('search-input').form.submit();
}