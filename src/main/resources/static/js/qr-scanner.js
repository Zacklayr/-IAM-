/* ===== QR Scanner helper (optional standalone library wrapper) ===== */
/* Этот файл подключается на страницах со сканированием QR.
   Основная логика сканирования через камера реализована в attendance.html
   через navigator.mediaDevices.getUserMedia. Здесь можно подключить
   библиотеку jsQR для декодирования QR из видеопотока. */

// Заглушка для интеграции с jsQR (подключается отдельно при необходимости)
window.IAM_QrScanner = {
    supported: !!(
        window.MediaStreamTrack &&
        typeof navigator.mediaDevices !== 'undefined' &&
        typeof navigator.mediaDevices.getUserMedia !== 'undefined'
    ),

    isAvailable: function() {
        return this.supported;
    }
};