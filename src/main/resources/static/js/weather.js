document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('searchForm');
  const qInput = document.getElementById('q');
  const result = document.getElementById('result');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const q = qInput.value.trim();
    if (!q) return;

    result.innerHTML = '<p>Loading...</p>';

    try {
      const resp = await fetch(`/v1/weather/current?q=${encodeURIComponent(q)}`);
      if (!resp.ok) throw new Error(`API error ${resp.status}`);
      const data = await resp.json();

      result.innerHTML = `
        <h2>${escapeHtml(data.locationName)}, ${escapeHtml(data.country)}</h2>
        <p><strong>${escapeHtml(data.condition)}</strong></p>
        <p>Temperature: ${data.tempC} °C</p>
        <p>Humidity: ${data.humidity}%</p>
      `;
    } catch (err) {
      console.error(err);
      result.innerHTML = `<p class="error">Could not load weather: ${escapeHtml(err.message)}</p>`;
    }
  });

  function escapeHtml(s) {
    return String(s)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }
});
