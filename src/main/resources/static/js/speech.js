/*
 * Lingua Space — pronunciation with the browser's own speech synthesis.
 *
 * Cost: zero. No TTS API, no key, no server call — the browser reads the text
 * out loud (Web Speech API). Speed is one shared toggle (normal / slow) stored
 * in localStorage, so every page agrees on it.
 *
 * Usage:
 *   LinguaSpeech.button("record", { lang: "en-US" })     -> <button> you can put next to a word
 *   LinguaSpeech.button(sentence, { label: "예문 듣기" })  -> labelled button
 *   LinguaSpeech.speak("record")                          -> speak now
 *   LinguaSpeech.toggle()                                 -> speed toggle button
 *   LinguaSpeech.supported()                              -> false in browsers without speech
 */
(function (global) {
    "use strict";

    const RATE_KEY = "lingua-space-speech-rate";
    const SLOW = 0.6;
    const NORMAL = 1;
    const RATE_LABEL = { normal: "보통", slow: "느리게" };
    const RATE_EVENT = "lingua:speech-rate";
    const SUPPORTED_TEXT = "이 브라우저는 음성 재생을 지원하지 않습니다. Chrome·Edge·Safari 최신 버전에서 사용해 주세요.";

    let playingButton = null;
    let voiceCache = new Map();

    function supported() {
        return typeof global.speechSynthesis !== "undefined"
            && typeof global.SpeechSynthesisUtterance === "function";
    }

    // ---------- speed preference ----------

    function rateMode() {
        try {
            return global.localStorage.getItem(RATE_KEY) === "slow" ? "slow" : "normal";
        } catch (error) {
            return "normal";
        }
    }

    function setRateMode(mode) {
        const next = mode === "slow" ? "slow" : "normal";
        try {
            global.localStorage.setItem(RATE_KEY, next);
        } catch (error) {
            /* private mode: the choice lasts for this visit only */
        }
        document.dispatchEvent(new CustomEvent(RATE_EVENT, { detail: next }));
        return next;
    }

    function rate() {
        return rateMode() === "slow" ? SLOW : NORMAL;
    }

    // ---------- voices ----------

    function baseLang(lang) {
        return String(lang || "en-US").replace("_", "-").slice(0, 2).toLowerCase();
    }

    function normalize(lang) {
        return String(lang || "en-US").replace("_", "-").toLowerCase();
    }

    function pickVoice(lang) {
        if (!supported()) return null;
        const wanted = normalize(lang);
        if (voiceCache.has(wanted)) return voiceCache.get(wanted);
        const voices = global.speechSynthesis.getVoices() || [];
        if (!voices.length) return null; // listed later through voiceschanged
        const base = baseLang(lang);
        const voice = voices.find(v => normalize(v.lang) === wanted && v.localService)
            || voices.find(v => normalize(v.lang) === wanted)
            || voices.find(v => normalize(v.lang).startsWith(base) && v.localService)
            || voices.find(v => normalize(v.lang).startsWith(base))
            || null;
        if (voice) voiceCache.set(wanted, voice);
        return voice;
    }

    if (supported()) {
        pickVoice("en-US");
        if (typeof global.speechSynthesis.addEventListener === "function") {
            global.speechSynthesis.addEventListener("voiceschanged", () => {
                voiceCache = new Map();
            });
        }
    }

    // ---------- speaking ----------

    function clearPlaying() {
        if (!playingButton) return;
        playingButton.classList.remove("is-speaking");
        playingButton.removeAttribute("aria-busy");
        if (playingButton.dataset.speechLabel) {
            playingButton.setAttribute("aria-label", playingButton.dataset.speechLabel);
        }
        playingButton = null;
    }

    function stop() {
        if (!supported()) return;
        global.speechSynthesis.cancel();
        clearPlaying();
    }

    function speak(text, options) {
        const opts = options || {};
        const value = String(text == null ? "" : text).trim();
        if (!supported() || !value) return false;

        const lang = opts.lang || "en-US";
        global.speechSynthesis.cancel();
        clearPlaying();

        const utterance = new global.SpeechSynthesisUtterance(value);
        utterance.lang = lang;
        utterance.rate = typeof opts.rate === "number" ? opts.rate : rate();
        utterance.pitch = 1;

        const voice = pickVoice(lang);
        if (voice) utterance.voice = voice;

        const button = opts.button || null;
        if (button) {
            playingButton = button;
            button.dataset.speechLabel = button.dataset.speechLabel || button.getAttribute("aria-label") || "";
            button.classList.add("is-speaking");
            button.setAttribute("aria-busy", "true");
            button.setAttribute("aria-label", "재생 중: " + value);
        }

        const finish = () => {
            if (playingButton === button) clearPlaying();
        };

        utterance.onend = () => {
            finish();
            if (typeof opts.onend === "function") opts.onend();
        };
        utterance.onerror = event => {
            const why = (event && event.error) || "speech-error";
            finish();
            // “interrupted”/“canceled” only mean a newer word took over.
            if (why !== "interrupted" && why !== "canceled") {
                document.dispatchEvent(new CustomEvent("lingua:speech-error", {
                    detail: { error: why, text: value }
                }));
            }
        };

        global.speechSynthesis.speak(utterance);
        return true;
    }

    // ---------- buttons ----------

    function speakerIcon() {
        const icon = document.createElement("span");
        icon.className = "speak-icon";
        icon.setAttribute("aria-hidden", "true");
        icon.textContent = "🔊";
        return icon;
    }

    function button(text, options) {
        const opts = options || {};
        const lang = opts.lang || "en-US";
        const value = String(text == null ? "" : text).trim();

        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "speak-btn" + (opts.className ? " " + opts.className : "");
        btn.appendChild(speakerIcon());

        if (opts.label) {
            const span = document.createElement("span");
            span.textContent = opts.label;
            btn.appendChild(span);
        }

        const spokenLabel = opts.ariaLabel
            || (opts.label ? opts.label + ": " + value : "발음 듣기: " + value);
        btn.setAttribute("aria-label", spokenLabel);
        btn.dataset.speechLabel = spokenLabel;

        if (!supported()) {
            btn.disabled = true;
            btn.title = SUPPORTED_TEXT;
            return btn;
        }

        btn.title = opts.title || (lang.slice(0, 2) === "ko" ? "한국어 발음 듣기" : "영어 발음 듣기");
        btn.addEventListener("click", event => {
            // Buttons can sit inside a clickable card (the flashcard flips on click).
            event.stopPropagation();
            event.preventDefault();
            if (btn.classList.contains("is-speaking")) {
                stop();
                return;
            }
            speak(value, { lang: lang, button: btn });
        });
        return btn;
    }

    function toggle(options) {
        const opts = options || {};
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "speed-toggle" + (opts.className ? " " + opts.className : "");

        const paint = () => {
            const mode = rateMode();
            btn.textContent = "속도: " + RATE_LABEL[mode];
            btn.setAttribute("aria-pressed", String(mode === "slow"));
            btn.title = mode === "slow" ? "지금은 느리게 읽습니다. 눌러서 보통 속도로" : "지금은 보통 속도로 읽습니다. 눌러서 느리게";
        };

        if (!supported()) {
            btn.disabled = true;
            btn.title = SUPPORTED_TEXT;
            paint();
            return btn;
        }

        paint();
        btn.addEventListener("click", event => {
            event.stopPropagation();
            setRateMode(rateMode() === "slow" ? "normal" : "slow");
        });
        // Another toggle on the same page changed the preference.
        document.addEventListener(RATE_EVENT, paint);
        return btn;
    }

    /**
     * A small line of text for browsers without speech, so the feature never
     * fails silently. Returns null when speech works.
     */
    function unsupportedNotice() {
        if (supported()) return null;
        const p = document.createElement("p");
        p.className = "speech-unsupported";
        p.textContent = SUPPORTED_TEXT;
        return p;
    }

    global.LinguaSpeech = {
        supported: supported,
        speak: speak,
        stop: stop,
        button: button,
        toggle: toggle,
        unsupportedNotice: unsupportedNotice,
        rateMode: rateMode
    };
})(window);
