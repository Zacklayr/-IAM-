window.IAM_QrScanner = {
    supported: Boolean(navigator.mediaDevices?.getUserMedia && window.BarcodeDetector),
    async start(video, onDetected, onError) {
        if (!this.supported) {
            throw new Error('Сканирование QR недоступно. Используйте поддерживаемый браузер и защищенное HTTPS-соединение.');
        }

        const detector = new window.BarcodeDetector({ formats: ['qr_code'] });
        const stream = await navigator.mediaDevices.getUserMedia({
            video: { facingMode: { ideal: 'environment' } },
            audio: false
        });
        video.srcObject = stream;
        try {
            await video.play();
        } catch (error) {
            stream.getTracks().forEach((track) => track.stop());
            video.srcObject = null;
            throw error;
        }

        let active = true;
        let detecting = false;
        let frameRequest = null;
        const stop = () => {
            active = false;
            if (frameRequest != null) cancelAnimationFrame(frameRequest);
            stream.getTracks().forEach((track) => track.stop());
            video.srcObject = null;
        };
        const scanFrame = async () => {
            if (!active) return;
            if (!detecting && video.readyState >= HTMLMediaElement.HAVE_CURRENT_DATA) {
                detecting = true;
                try {
                    const codes = await detector.detect(video);
                    if (codes.length > 0) {
                        const token = codes[0].rawValue;
                        stop();
                        onDetected(token);
                        return;
                    }
                } catch (error) {
                    stop();
                    if (onError) onError(error);
                    return;
                } finally {
                    detecting = false;
                }
            }
            if (active) frameRequest = requestAnimationFrame(scanFrame);
        };

        frameRequest = requestAnimationFrame(scanFrame);
        return { stop };
    }
};
