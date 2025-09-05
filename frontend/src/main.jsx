import React, { useState } from 'react';
import ReactDOM from 'react-dom/client';

function ChatBox() {
  const [text, setText] = useState('');
  const [logs, setLogs] = useState([]);

  const send = async () => {
    if (!text.trim()) return;
    setLogs(l => [...l, {from:'user', text}]);
    try {
      const res = await fetch('http://localhost:8080/api/chat/message', {
        method:'POST',
        headers:{'Content-Type':'application/json'},
        body: JSON.stringify({ userId: 'user-1', message: text })
      });
      const data = await res.json();
      setLogs(l => [...l, {from:'bot', text: data.reply}]);
    } catch (e) {
      setLogs(l => [...l, {from:'bot', text: 'Service unavailable'}]);
    }
    setText('');
  };

  return (<div style={{maxWidth:720, margin:'20px auto'}}>
    <h2>Stan Chat</h2>
    <div style={{border:'1px solid #ddd', height:300, padding:10, overflowY:'auto'}}>
      {logs.map((m,i)=>(<div key={i} style={{textAlign: m.from==='bot' ? 'left' : 'right', margin:8}}>
        <div style={{display:'inline-block', padding:'8px 12px', borderRadius:12, background: m.from==='bot' ? '#f0f0f0' : '#007bff', color: m.from==='bot' ? '#000' : '#fff'}}>{m.text}</div>
      </div>))}
    </div>
    <div style={{display:'flex', marginTop:10}}>
      <input value={text} onChange={e=>setText(e.target.value)} style={{flex:1, padding:8}} />
      <button onClick={send} style={{marginLeft:8, padding:'8px 12px'}}>Send</button>
    </div>
  </div>);
}

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(<ChatBox />);
