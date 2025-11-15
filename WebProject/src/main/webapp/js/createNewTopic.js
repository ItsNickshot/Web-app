function createTopic() {
    const name = document.getElementById('name').value;
    const description = document.getElementById('description').value;
    
    if (!name || !description) {
        document.getElementById('topicResult').innerHTML = 'Please enter both name and description!';
        return;
    }
    
    const data = {
        name: name,
        description: description
    };
    
    fetch('/createTopic', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(data)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            document.getElementById('topicResult').innerHTML = 
                `Topic created successfully! ID: ${data.topicId}`;
            document.getElementById('name').value = '';
            document.getElementById('description').value = '';
        } else {
            document.getElementById('topicResult').innerHTML = data.message;
        }
    })
    .catch(error => {
        document.getElementById('topicResult').innerHTML = 'Error creating topic!';
    });
}