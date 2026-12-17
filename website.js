// The Pages build writes this metadata alongside the APK. The download itself
// is a same-origin static file, so visitors don't need the GitHub API or a redirect.
fetch('release.json').then(response => {
  if (!response.ok) throw new Error('Release information unavailable');
  return response.json();
}).then(release => {
  if (typeof release.version === 'string' && release.version.length < 40) {
    document.querySelectorAll('[data-release]').forEach(node => { node.textContent = release.version; });
  }
}).catch(() => { /* Keep the generic "Latest version" label if unavailable. */ });
