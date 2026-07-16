(function () {
  function showFallback() {
    if (document.querySelector('#waifu, #phantom-companion')) return;
    document.body.insertAdjacentHTML('beforeend', '<aside id="phantom-companion" aria-label="站点看板娘离线提示"><button type="button" class="phantom-companion-close" aria-label="关闭">×</button><img src="/assets/arknights/kaltsit-e1-official.png" alt="凯尔希立绘"><p>看板娘正在连接星海…<br><small>网络恢复后刷新页面即可启用 Live2D。</small></p></aside>');
    document.querySelector('.phantom-companion-close').addEventListener('click', function () {
      document.querySelector('#phantom-companion').remove();
    });
  }
  window.addEventListener('load', function () {
    window.setTimeout(function () {
      if (!document.querySelector('#waifu')) showFallback();
    }, 6500);
  });
}());
