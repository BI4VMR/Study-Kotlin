/* ==========================================================================
   南京赛维柯生物 — 产品服务手册站点
   Vanilla JS interactions: tabs + scrollspy, search, marquee, form, modals
   ========================================================================== */
(function () {
  'use strict';

  document.documentElement.classList.add('js-ready');

  const $ = (selector, ctx = document) => ctx.querySelector(selector);
  const $$ = (selector, ctx = document) => Array.from(ctx.querySelectorAll(selector));
  const prefersReduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  function escapeHtml(value) {
    return String(value == null ? '' : value)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#039;');
  }

  let toastTimer = null;
  function showToast(message) {
    const toast = $('#toast');
    if (!toast) return;
    toast.textContent = message;
    toast.classList.add('is-visible');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove('is-visible'), 3400);
  }

  function init() {
    /* ----------------------------------------------------------------------
       Elements
       ---------------------------------------------------------------------- */
    const header = $('#siteHeader');
    const tabsWrap = $('#sectionTabs');
    const tabs = tabsWrap ? $$('.tab', tabsWrap) : [];
    const tabPrev = $('#tabPrev');
    const tabNext = $('#tabNext');
    const tabProgress = $('#tabProgress');
    const backTop = $('#backTop');
    const yearEl = $('#year');

    const sections = tabs.map((tab) => ({
      id: tab.dataset.target,
      tab,
      el: document.getElementById(tab.dataset.target)
    })).filter((item) => item.el);

    if (yearEl) yearEl.textContent = String(new Date().getFullYear());

    /* ----------------------------------------------------------------------
       Header, tab bar, smooth scroll + scrollspy
       ---------------------------------------------------------------------- */
    let activeId = 'home';
    let isLocked = false;
    let animId = null;
    let cancelAnim = null;
    let scrollTicking = false;

    const getOffset = () => (header ? header.offsetHeight : 122);
    const getMaxScroll = () => Math.max(0, document.documentElement.scrollHeight - window.innerHeight);

    function centerTab(tab, instant) {
      if (!tabsWrap || !tab) return;
      const wrapRect = tabsWrap.getBoundingClientRect();
      const tabRect = tab.getBoundingClientRect();
      const targetLeft = tabsWrap.scrollLeft + (tabRect.left - wrapRect.left) -
        (tabsWrap.clientWidth - tabRect.width) / 2;
      const left = Math.max(0, Math.min(targetLeft, tabsWrap.scrollWidth - tabsWrap.clientWidth));
      if (typeof tabsWrap.scrollTo === 'function') {
        tabsWrap.scrollTo({ left, behavior: (instant || prefersReduced) ? 'auto' : 'smooth' });
      } else {
        tabsWrap.scrollLeft = left;
      }
    }

    function setActiveTab(id, opts = {}) {
      const entry = sections.find((item) => item.id === id);
      if (!entry) return;
      const changed = activeId !== id;
      activeId = id;
      sections.forEach((item) => {
        const isActive = item.id === id;
        item.tab.classList.toggle('is-active', isActive);
        item.tab.setAttribute('aria-selected', isActive ? 'true' : 'false');
        item.tab.setAttribute('tabindex', isActive ? '0' : '-1');
      });
      if (changed || opts.center) centerTab(entry.tab, opts.instant);
      if (opts.updateHash && window.history && history.replaceState) {
        try { history.replaceState(null, '', '#' + id); } catch (err) { /* file:// can reject */ }
      }
    }

    function spySection() {
      const y = window.scrollY || window.pageYOffset || 0;
      const max = getMaxScroll();
      if (max > 0 && y >= max - 2) return 'contact';
      const line = y + getOffset() + Math.min(window.innerHeight * 0.26, 190);
      let current = sections.length ? sections[0].id : 'home';
      for (const item of sections) {
        const top = item.el.getBoundingClientRect().top + y;
        if (top <= line + 1) current = item.id;
        else break;
      }
      return current;
    }

    function updateScrollState() {
      const y = window.scrollY || window.pageYOffset || 0;
      const max = getMaxScroll();
      if (header) header.classList.toggle('is-scrolled', y > 24);
      if (backTop) backTop.classList.toggle('is-visible', y > 300);
      if (tabProgress) {
        const pct = max > 0 ? Math.max(0, Math.min(100, (y / max) * 100)) : 0;
        tabProgress.style.width = pct.toFixed(2) + '%';
      }
      if (!isLocked) {
        const current = spySection();
        if (current !== activeId) setActiveTab(current, { center: true });
      }
    }

    function onScroll() {
      if (scrollTicking) return;
      scrollTicking = true;
      requestAnimationFrame(() => {
        scrollTicking = false;
        updateScrollState();
      });
    }

    function stopScrollAnimation() {
      if (animId) cancelAnimationFrame(animId);
      animId = null;
      isLocked = false;
      cancelAnim = null;
    }

    function animateScrollTo(targetY) {
      const max = getMaxScroll();
      const target = Math.max(0, Math.min(targetY, max));
      const start = window.scrollY || window.pageYOffset || 0;
      const distance = target - start;
      stopScrollAnimation();

      if (Math.abs(distance) < 2 || prefersReduced) {
        window.scrollTo(0, target);
        isLocked = false;
        updateScrollState();
        return;
      }

      isLocked = true;
      const duration = Math.min(1000, Math.max(480, 420 + Math.abs(distance) * 0.16));
      const startTime = performance.now();

      cancelAnim = function () {
        stopScrollAnimation();
        updateScrollState();
      };

      function step(now) {
        const progress = Math.min(1, (now - startTime) / duration);
        const eased = progress < 0.5
          ? 4 * progress * progress * progress
          : 1 - Math.pow(-2 * progress + 2, 3) / 2;
        window.scrollTo(0, start + distance * eased);
        if (progress < 1) {
          animId = requestAnimationFrame(step);
        } else {
          animId = null;
          cancelAnim = null;
          window.scrollTo(0, target);
          isLocked = false;
          const current = spySection();
          if (current !== activeId) setActiveTab(current, { center: true });
          updateScrollState();
        }
      }

      animId = requestAnimationFrame(step);
    }

    function goToSection(id, opts = {}) {
      const entry = sections.find((item) => item.id === id);
      if (!entry) return;
      const y = id === 'home'
        ? 0
        : entry.el.getBoundingClientRect().top + (window.scrollY || window.pageYOffset || 0) - getOffset() + 1;
      setActiveTab(id, { center: true, updateHash: opts.fromUser !== false });
      animateScrollTo(y, id);
    }

    // Cancel programmatic scrolling as soon as the visitor takes over.
    window.addEventListener('wheel', () => { if (isLocked && cancelAnim) cancelAnim(); }, { passive: true });
    window.addEventListener('touchstart', () => { if (isLocked && cancelAnim) cancelAnim(); }, { passive: true });
    window.addEventListener('keydown', (e) => {
      if (!isLocked || !cancelAnim) return;
      const tag = (e.target && e.target.tagName || '').toLowerCase();
      if (['input', 'textarea', 'select', 'button', 'a'].includes(tag)) return;
      if (['ArrowUp', 'ArrowDown', 'PageUp', 'PageDown', 'Home', 'End', ' '].includes(e.key)) cancelAnim();
    });

    if (tabsWrap) {
      tabsWrap.addEventListener('click', (e) => {
        const tab = e.target.closest('.tab');
        if (!tab) return;
        goToSection(tab.dataset.target, { fromUser: true });
      });

      tabsWrap.addEventListener('keydown', (e) => {
        const current = tabs.indexOf(document.activeElement);
        if (current < 0) return;
        let next = null;
        if (e.key === 'ArrowRight') next = (current + 1) % tabs.length;
        else if (e.key === 'ArrowLeft') next = (current - 1 + tabs.length) % tabs.length;
        else if (e.key === 'Home') next = 0;
        else if (e.key === 'End') next = tabs.length - 1;
        if (next === null) return;
        e.preventDefault();
        tabs[next].focus();
        goToSection(tabs[next].dataset.target, { fromUser: true });
      });
    }

    function updateTabArrows() {
      if (!tabsWrap || !tabPrev || !tabNext) return;
      const tabbar = tabsWrap.closest('.tabbar');
      const max = tabsWrap.scrollWidth - tabsWrap.clientWidth;
      const noOverflow = max <= 2;
      if (tabbar) tabbar.classList.toggle('is-no-overflow', noOverflow);
      tabPrev.disabled = noOverflow || tabsWrap.scrollLeft <= 2;
      tabNext.disabled = noOverflow || tabsWrap.scrollLeft >= max - 2;
    }

    function scrollTabsBy(direction) {
      if (!tabsWrap) return;
      tabsWrap.scrollBy({ left: direction * Math.max(200, tabsWrap.clientWidth * 0.5), behavior: prefersReduced ? 'auto' : 'smooth' });
    }
    if (tabPrev) tabPrev.addEventListener('click', () => scrollTabsBy(-1));
    if (tabNext) tabNext.addEventListener('click', () => scrollTabsBy(1));
    if (tabsWrap) tabsWrap.addEventListener('scroll', updateTabArrows, { passive: true });

    // Anchor links anywhere on the page that point at a section.
    document.addEventListener('click', (e) => {
      const link = e.target.closest('a[href]');
      if (!link) return;
      const href = link.getAttribute('href') || '';
      if (href.charAt(0) !== '#') return;
      const id = href.slice(1);
      if (!sections.some((item) => item.id === id)) return;
      e.preventDefault();
      if (modalOpen) closeModal();
      if (searchOpen) closeSearch();
      goToSection(id, { fromUser: true });
    });

    if (backTop) {
      backTop.addEventListener('click', () => goToSection('home', { fromUser: true }));
    }

    window.addEventListener('scroll', onScroll, { passive: true });
    window.addEventListener('resize', () => {
      updateTabArrows();
      onScroll();
    });
    window.addEventListener('load', () => {
      updateTabArrows();
      updateScrollState();
    });

    /* ----------------------------------------------------------------------
       Site search
       ---------------------------------------------------------------------- */
    const searchToggle = $('#searchToggle');
    const searchPanel = $('#searchPanel');
    const searchForm = $('#searchForm');
    const searchInput = $('#searchInput');
    const searchResults = $('#searchResults');
    let searchOpen = false;

    const searchIndex = sections.map((item, i) => {
      const heading = item.el.querySelector('h1, h2');
      const paragraph = item.el.querySelector('p');
      const eyebrow = item.el.querySelector('.eyebrow');
      const label = item.tab.textContent.trim();
      const title = heading ? heading.textContent.trim().replace(/\s+/g, ' ') : label;
      const desc = paragraph ? paragraph.textContent.trim().replace(/\s+/g, ' ') : '';
      const kicker = eyebrow ? eyebrow.textContent.trim().replace(/\s+/g, ' ') : '';
      const body = (item.el.textContent || '').replace(/\s+/g, ' ').trim();
      return {
        id: item.id,
        label,
        title,
        desc,
        kicker,
        order: i,
        labelLower: label.toLowerCase(),
        titleLower: title.toLowerCase(),
        kickerLower: kicker.toLowerCase(),
        haystack: (label + ' ' + title + ' ' + kicker + ' ' + body).toLowerCase()
      };
    });

    function snippet(text, max) {
      const clean = text.replace(/\s+/g, ' ').trim();
      return clean.length > max ? clean.slice(0, max - 1).replace(/\s+\S*$/, '') + '…' : clean;
    }

    function renderSearch(query) {
      if (!searchResults) return;
      const q = query.trim().toLowerCase();
      let html = '';
      if (!q) {
        html += '<p class="search-results-title">快速跳转至板块</p>';
        searchIndex.forEach((item) => {
          html += `<button type="button" class="search-result" role="option" data-search-target="${item.id}">
            <span><strong>${escapeHtml(item.label)} — ${escapeHtml(item.title)}</strong><span>${escapeHtml(snippet(item.kicker || item.desc, 92))}</span></span>
            <svg class="icon"><use href="#i-arrow-right"/></svg>
          </button>`;
        });
        searchResults.innerHTML = html;
        return;
      }
      const tokens = q.split(/\s+/).filter(Boolean);
      const matches = [];
      searchIndex.forEach((item) => {
        let score = 0;
        let ok = true;
        tokens.forEach((token) => {
          if (!item.haystack.includes(token)) { ok = false; return; }
          if (item.labelLower.includes(token)) score += 6;
          if (item.titleLower.includes(token)) score += 4;
          if (item.kickerLower.includes(token)) score += 2;
          score += 1;
        });
        if (ok) matches.push({ item, score });
      });
      matches.sort((a, b) => b.score - a.score || a.item.order - b.item.order);
      if (!matches.length) {
        searchResults.innerHTML = `<p class="search-empty">未找到与“${escapeHtml(query.trim())}”匹配的板块，试试“分子对接”“分子动力学”“化合物库”“抗体”或“联系”。</p>`;
        return;
      }
      html += `<p class="search-results-title">${matches.length} 个匹配板块</p>`;
      matches.slice(0, 8).forEach(({ item }) => {
        html += `<button type="button" class="search-result" role="option" data-search-target="${item.id}">
          <span><strong>${escapeHtml(item.title)}</strong><span>${escapeHtml(item.label)} · ${escapeHtml(snippet(item.desc || item.kicker, 104))}</span></span>
          <svg class="icon"><use href="#i-arrow-right"/></svg>
        </button>`;
      });
      searchResults.innerHTML = html;
    }

    function openSearch() {
      if (!searchPanel || !searchToggle || searchOpen) return;
      searchOpen = true;
      searchPanel.hidden = false;
      searchToggle.setAttribute('aria-expanded', 'true');
      renderSearch(searchInput ? searchInput.value : '');
      requestAnimationFrame(() => { if (searchInput) searchInput.focus(); });
    }

    function closeSearch() {
      if (!searchPanel || !searchToggle || !searchOpen) return;
      searchOpen = false;
      searchPanel.hidden = true;
      searchToggle.setAttribute('aria-expanded', 'false');
    }

    if (searchToggle) {
      searchToggle.addEventListener('click', () => { searchOpen ? closeSearch() : openSearch(); });
    }
    if (searchInput) {
      searchInput.addEventListener('input', () => renderSearch(searchInput.value));
    }
    if (searchForm) {
      searchForm.addEventListener('submit', (e) => {
        e.preventDefault();
        if (!searchInput || !searchInput.value.trim()) { if (searchInput) searchInput.focus(); return; }
        const first = searchResults ? searchResults.querySelector('.search-result') : null;
        if (first) first.click();
        else showToast('未找到匹配的板块，请尝试其他关键词。');
      });
    }
    if (searchResults) {
      searchResults.addEventListener('click', (e) => {
        const result = e.target.closest('.search-result');
        if (!result) return;
        const id = result.dataset.searchTarget;
        closeSearch();
        goToSection(id, { fromUser: true });
      });
    }
    document.addEventListener('click', (e) => {
      if (!searchOpen) return;
      if (searchPanel && searchPanel.contains(e.target)) return;
      if (searchToggle && searchToggle.contains(e.target)) return;
      closeSearch();
    });

    /* ----------------------------------------------------------------------
       Partner logo marquee: clone the group so the loop is seamless
       ---------------------------------------------------------------------- */
    const logoTrack = $('#logoTrack');
    if (logoTrack) {
      const group = logoTrack.querySelector('.logo-group');
      if (group) {
        for (let i = 0; i < 2; i++) {
          const clone = group.cloneNode(true);
          clone.setAttribute('aria-hidden', 'true');
          logoTrack.appendChild(clone);
        }
      }
    }

    /* ----------------------------------------------------------------------
       Quick inquiry widget
       ---------------------------------------------------------------------- */
    const quickQuote = $('#quickQuote');
    const quoteClose = $('#quoteClose');
    const quoteFab = $('#quoteFab');
    if (quickQuote && quoteClose && quoteFab) {
      quoteClose.addEventListener('click', () => {
        quickQuote.classList.add('is-hidden');
        quickQuote.setAttribute('aria-hidden', 'true');
        quoteFab.classList.add('is-visible');
        document.body.classList.add('quote-collapsed');
      });
      quoteFab.addEventListener('click', () => {
        quickQuote.classList.remove('is-hidden');
        quickQuote.removeAttribute('aria-hidden');
        quoteFab.classList.remove('is-visible');
        document.body.classList.remove('quote-collapsed');
      });
    }

    /* ----------------------------------------------------------------------
       Inquiry form validation + success state
       ---------------------------------------------------------------------- */
    const inquiryForm = $('#inquiryForm');
    const formSuccess = $('#formSuccess');
    const sendAnother = $('#sendAnother');

    if (inquiryForm && formSuccess) {
      const rules = {
        fullname: (v) => v.trim() ? '' : '请输入您的姓名。',
        phone: (v) => !v.trim() ? '' : (/^[+()\d\s.\-]{7,20}$/.test(v.trim()) ? '' : '请输入有效的联系电话。'),
        email: (v) => {
          if (!v.trim()) return '请输入您的邮箱地址。';
          return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v.trim()) ? '' : '请输入有效的邮箱地址。';
        },
        services: (v) => v.trim() ? '' : '请填写您感兴趣的服务。',
        org: (v) => v.trim() ? '' : '请输入您的单位或机构名称。'
      };

      function validateField(input) {
        const rule = rules[input.name];
        if (!rule) return true;
        const message = rule(input.value);
        const field = input.closest('.field');
        const errorEl = field ? field.querySelector('.field-error') : null;
        if (field) field.classList.toggle('is-invalid', Boolean(message));
        if (errorEl) errorEl.textContent = message;
        input.setAttribute('aria-invalid', message ? 'true' : 'false');
        return !message;
      }

      const validatedInputs = $$('input, textarea', inquiryForm).filter((el) => rules[el.name]);

      validatedInputs.forEach((input) => {
        input.addEventListener('input', () => {
          const field = input.closest('.field');
          if (field && field.classList.contains('is-invalid')) validateField(input);
        });
        input.addEventListener('blur', () => {
          const field = input.closest('.field');
          if (input.value.trim() || (field && field.classList.contains('is-invalid'))) validateField(input);
        });
      });

      inquiryForm.addEventListener('submit', (e) => {
        e.preventDefault();
        let firstInvalid = null;
        validatedInputs.forEach((input) => {
          const ok = validateField(input);
          if (!ok && !firstInvalid) firstInvalid = input;
        });
        if (firstInvalid) {
          firstInvalid.focus();
          return;
        }
        const submitBtn = inquiryForm.querySelector('.submit-btn');
        if (!submitBtn || submitBtn.disabled) return;
        const originalLabel = submitBtn.textContent;
        submitBtn.disabled = true;
        submitBtn.textContent = '提交中…';
        setTimeout(() => {
          submitBtn.disabled = false;
          submitBtn.textContent = originalLabel;
          inquiryForm.reset();
          validatedInputs.forEach((input) => {
            const field = input.closest('.field');
            if (field) field.classList.remove('is-invalid');
            input.removeAttribute('aria-invalid');
          });
          inquiryForm.hidden = true;
          formSuccess.hidden = false;
          if (sendAnother) sendAnother.focus({ preventScroll: true });
          showToast('需求提交成功！项目经理将尽快与您联系。');
        }, 520);
      });

      if (sendAnother) {
        sendAnother.addEventListener('click', () => {
          formSuccess.hidden = true;
          inquiryForm.hidden = false;
          inquiryForm.reset();
          const first = inquiryForm.querySelector('#fullname');
          if (first) first.focus();
        });
      }
    }

    /* ----------------------------------------------------------------------
       Modal / dialog engine
       ---------------------------------------------------------------------- */
    const modal = $('#modal');
    const modalBody = $('#modalBody');
    const modalDialog = modal ? $('.modal-dialog', modal) : null;
    let modalOpen = false;
    let lastFocused = null;

    function openModal(key) {
      if (!modal || !modalBody || !modalDialog) return;
      const content = (window.SAVIK_MODAL_CONTENT || {})[key];
      if (!content) return;
      closeSearch();
      lastFocused = document.activeElement;
      modalBody.innerHTML = `<span class="modal-kicker">${escapeHtml(content.kicker)}</span>
        <h2 class="modal-title" id="modalTitle">${escapeHtml(content.title)}</h2>
        ${content.html}`;
      modal.hidden = false;
      modalOpen = true;
      const scrollbar = window.innerWidth - document.documentElement.clientWidth;
      if (scrollbar > 0) document.body.style.paddingRight = scrollbar + 'px';
      document.body.classList.add('modal-open');
      requestAnimationFrame(() => {
        if (modalDialog) modalDialog.focus({ preventScroll: true });
      });
    }

    function closeModal() {
      if (!modal || !modalOpen) return;
      modalOpen = false;
      modal.hidden = true;
      if (modalBody) modalBody.innerHTML = '';
      document.body.classList.remove('modal-open');
      document.body.style.paddingRight = '';
      if (lastFocused && typeof lastFocused.focus === 'function') {
        lastFocused.focus({ preventScroll: true });
      }
      lastFocused = null;
    }

    document.addEventListener('click', (e) => {
      const trigger = e.target.closest('[data-modal]');
      if (!trigger) return;
      e.preventDefault();
      openModal(trigger.dataset.modal);
    });

    if (modal) {
      modal.addEventListener('click', (e) => {
        if (e.target.closest('[data-modal-close]')) closeModal();
      });
    }

    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        if (modalOpen) { closeModal(); return; }
        if (searchOpen) { closeSearch(); if (searchToggle) searchToggle.focus(); return; }
      }
      if (e.key === 'Tab' && modalOpen && modalDialog) {
        const focusables = $$('a[href], button:not([disabled]), input:not([disabled]), textarea:not([disabled]), select:not([disabled]), [tabindex]:not([tabindex="-1"])', modalDialog)
          .filter((el) => el.offsetParent !== null);
        if (!focusables.length) { e.preventDefault(); return; }
        const first = focusables[0];
        const last = focusables[focusables.length - 1];
        if (e.shiftKey && (document.activeElement === first || document.activeElement === modalDialog)) {
          e.preventDefault();
          last.focus();
        } else if (!e.shiftKey && document.activeElement === last) {
          e.preventDefault();
          first.focus();
        }
      }
    });

    /* ----------------------------------------------------------------------
       Reveal on scroll
       ---------------------------------------------------------------------- */
    const revealEls = $$('.reveal');
    if (prefersReduced || !('IntersectionObserver' in window)) {
      revealEls.forEach((el) => el.classList.add('is-inview'));
    } else {
      const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-inview');
            observer.unobserve(entry.target);
          }
        });
      }, { threshold: 0.08, rootMargin: '0px 0px -30px 0px' });
      revealEls.forEach((el) => observer.observe(el));
    }

    /* ----------------------------------------------------------------------
       Initial state
       ---------------------------------------------------------------------- */
    updateScrollState();
    updateTabArrows();

    if (location.hash) {
      const id = location.hash.slice(1);
      if (sections.some((item) => item.id === id)) {
        setTimeout(() => goToSection(id, { fromUser: false }), 80);
      }
    }
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
