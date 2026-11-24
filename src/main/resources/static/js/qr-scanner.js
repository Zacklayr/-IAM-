window.IAM_QrScanner = {
    supported: Boolean(navigator.mediaDevices?.getUserMedia),
    async start(video, onDetected) {
        if (!this.supported || !window.jsQR) throw new Error('Сканирование QR недоступно. Разрешите камеру или используйте ручной ввод.');
        const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: { ideal: 'environment' } }, audio: false });
        video.srcObject = stream; await video.play();
        const canvas = document.createElement('canvas');
        const context = canvas.getContext('2d', { willReadFrequently: true });
        let active = true;
        const tick = () => {
            if (!active) return;
            if (video.readyState >= HTMLMediaElement.HAVE_CURRENT_DATA && video.videoWidth) {
                canvas.width = video.videoWidth; canvas.height = video.videoHeight;
                context.drawImage(video, 0, 0, canvas.width, canvas.height);
                const code = window.jsQR(context.getImageData(0, 0, canvas.width, canvas.height).data, canvas.width, canvas.height);
                if (code?.data) { onDetected(code.data); return; }
            }
            requestAnimationFrame(tick);
        };
        requestAnimationFrame(tick);
        return { stop() { active = false; stream.getTracks().forEach((track) => track.stop()); video.srcObject = null; } };
    }
};
