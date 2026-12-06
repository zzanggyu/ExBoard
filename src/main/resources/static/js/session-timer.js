const sessionTimer = document.querySelector("[data-session-seconds]");

if (sessionTimer) {
    const clock = sessionTimer.querySelector("time");
    // 화면을 열 때 받은 세션 제한 시간으로 표시용 종료 시각을 계산
    const deadline = Date.now() + Number(sessionTimer.dataset.sessionSeconds) * 1000;

    function showRemainingTime() {
        const remaining = Math.max(0, Math.ceil((deadline - Date.now()) / 1000));
        const minutes = String(Math.floor(remaining / 60)).padStart(2, "0");
        const seconds = String(remaining % 60).padStart(2, "0");

        clock.textContent = minutes + ":" + seconds;
        sessionTimer.hidden = false;

        if (remaining > 0) {
            window.setTimeout(showRemainingTime, 1000);
        }
    }

    showRemainingTime();
}
