import React, { useState } from 'react';
import './UrlShortner.css';

function UrlShortener() {
    const [longUrl, setLongUrl] = useState('');
    const [shortUrl, setShortUrl] = useState('');
    const [loading, setLoading] = useState(false);
    const [qrCode, setQrCode] = useState('');
    const [customize, setCustomize] = useState(false);
    const [customCode, setCustomCode] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setShortUrl('');
        setQrCode('');

        const requestBody = {
            longUrl: longUrl
        };

        if (customize && customCode.trim() !== '') {
            requestBody.customCode = customCode.trim();
        }

        try {
            const response = await fetch('http://localhost:8080/api/url/shorten', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(requestBody)
            });

            if (response.ok) {
                const data = await response.json();
                setShortUrl(data.shortUrl);
                setQrCode(data.qrCode);
            } else {
                const error = await response.text();
                alert(`Something went wrong!\n${error}`);
            }
        } catch (err) {
            console.error(err);
            alert('Error: Could not connect to backend');
        }

        setLoading(false);
    };

    return (
        <div className="url-container">
            <h2>🔗 URL Shortener</h2>
            <form onSubmit={handleSubmit}>
                <input
                    type="text"
                    placeholder="Paste your long URL here..."
                    value={longUrl}
                    onChange={(e) => setLongUrl(e.target.value)}
                    required
                />

                <div className="custom-toggle">
                    <input
                        type="checkbox"
                        checked={customize}
                        onChange={() => setCustomize(!customize)}
                        id="custom-toggle"
                    />
                    <label htmlFor="custom-toggle">I want a custom short code</label>
                </div>

                {customize && (
                    <input
                        type="text"
                        placeholder="Enter your custom code (e.g., mylink123)"
                        value={customCode}
                        onChange={(e) => setCustomCode(e.target.value)}
                        maxLength={20}
                        required
                    />
                )}

                <button type="submit" disabled={loading}>
                    {loading ? 'Shortening...' : 'Shorten URL'}
                </button>
            </form>

            {shortUrl && (
                <div className="result">
                    <p>Here’s your short URL:</p>
                    <a href={shortUrl} target="_blank" rel="noopener noreferrer">{shortUrl}</a>

                    {qrCode && (
                        <div style={{ marginTop: '15px' }}>
                            <p>Scan QR Code:</p>
                            <img src={qrCode} alt="QR Code" style={{ width: '150px' }} />
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}

export default UrlShortener;
