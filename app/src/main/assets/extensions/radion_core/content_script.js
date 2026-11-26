/**
 * Radion Spatial Browser Content Script (Compiled Bundle)
 */
(function() {
  function enhanceVideoElements() {
    var videos = document.querySelectorAll('video');
    for (var i = 0; i < videos.length; i++) {
      var video = videos[i];
      if (!video.dataset.radionEnhanced) {
        video.dataset.radionEnhanced = 'true';
        video.setAttribute('playsinline', 'true');
        video.setAttribute('webkit-playsinline', 'true');
      }
    }
  }

  var observer = new MutationObserver(function() {
    enhanceVideoElements();
  });

  if (document.body) {
    observer.observe(document.body, { childList: true, subtree: true });
    enhanceVideoElements();
  } else {
    document.addEventListener('DOMContentLoaded', function() {
      observer.observe(document.body, { childList: true, subtree: true });
      enhanceVideoElements();
    });
  }
})();
