document.addEventListener("submit", async (event) => {
    const form = event.target;
    const section = form.closest(".post-replies");
    if (!section || event.defaultPrevented) {
        return;
    }

    // 브라우저의 기본 폼 제출을 막고 아래 fetch에서 같은 요청을 보냄
    event.preventDefault();
    if (section.getAttribute("aria-busy") === "true") {
        return;
    }

    const error = section.querySelector("[data-reply-request-error]");
    error.hidden = true;
    section.querySelector("[data-reply-validation-error]")?.remove();
    section.setAttribute("aria-busy", "true");
    const submitButton = event.submitter;
    if (submitButton) {
        submitButton.disabled = true;
    }

    try {
        const response = await fetch(form.action, {
            method: "POST",
            body: new URLSearchParams(new FormData(form))
        });

        if (response.status === 401 || response.status === 403) {
            showError("로그인 상태를 확인한 뒤 다시 시도하세요.");
            return;
        }
        if (!response.ok) {
            showError("댓글을 처리하지 못했어요. 새로고침해 현재 상태를 확인해 주세요.");
            return;
        }

        const destination = new URL(response.url);
        if (destination.origin !== location.origin || destination.pathname !== location.pathname) {
            showError("로그인 상태를 확인한 뒤 다시 시도하세요.");
            return;
        }

        // 기존 JSP 응답에서 댓글 영역만 가져와 본문과 스크롤 위치를 유지합니다.
        const updatedPage = new DOMParser().parseFromString(await response.text(), "text/html");
        const updatedSection = updatedPage.querySelector(".post-replies");
        if (!updatedSection) {
            showError("댓글 목록을 갱신하지 못했어요. 새로고침해 현재 상태를 확인해 주세요.");
            return;
        }

        const validationError = updatedSection.querySelector("[data-reply-validation-error]");
        if (validationError) {
            showError(validationError.textContent);
            return;
        }

        section.replaceWith(updatedSection);
        updatedSection.querySelector("#replies-heading")?.focus({ preventScroll: true });
    } catch {
        showError("댓글 처리 결과를 확인하지 못했어요. 새로고침해 현재 상태를 확인해 주세요.");
    } finally {
        section.removeAttribute("aria-busy");
        if (submitButton) {
            submitButton.disabled = false;
        }
    }

    function showError(message) {
        error.textContent = message;
        error.hidden = false;
    }
});
