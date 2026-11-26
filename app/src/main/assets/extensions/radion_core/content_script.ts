/**
 * Radion Spatial Browser Content Script (TypeScript Source)
 * Enhances HTML5 video player fullscreen behavior and spatial interaction.
 */

(() => {
  // Ensure video elements have standard fullscreen triggers enabled
  function enhanceVideoElements(): void {
    const videos = document.querySelectorAll('video');
    videos.forEach((video: HTMLVideoElement) => {
      if (!video.dataset.radionEnhanced) {
        video.dataset.radionEnhanced = 'true';
        video.setAttribute('playsinline', 'true');
        video.setAttribute('webkit-playsinline', 'true');
      }
    });
  }

  // Observe DOM for dynamically loaded media (e.g., YouTube, Netflix, Twitch)
  const observer = new MutationObserver(() => {
    enhanceVideoElements();
  });

  if (document.body) {
    observer.observe(document.body, { childList: true, subtree: true });
    enhanceVideoElements();
  } else {
    document.addEventListener('DOMContentLoaded', () => {
      observer.observe(document.body, { childList: true, subtree: true });
      enhanceVideoElements();
    });
  }
})();
