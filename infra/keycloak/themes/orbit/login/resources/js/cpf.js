// Máscara de CPF no login: mostra 000.000.000-00 e envia só os dígitos
(() => {
    const looksLikeCpf = v => /^[\d.\-\s]+$/.test(v);

    const maskCpf = v => v.replace(/\D/g, '').slice(0, 11)
        .replace(/^(\d{3})(\d)/, '$1.$2')
        .replace(/^(\d{3})\.(\d{3})(\d)/, '$1.$2.$3')
        .replace(/\.(\d{3})(\d)/, '.$1-$2');

    const applyMask = field => {
        if (field && field.id === 'username' && looksLikeCpf(field.value)) {
            field.value = maskCpf(field.value);
        }
    };

    // enquanto digita ou cola
    document.addEventListener('input', e => applyMask(e.target), true);

    // quando a tela volta já preenchida (ex.: senha errada)
    document.addEventListener('DOMContentLoaded',
        () => applyMask(document.getElementById('username')));

    // antes de enviar: o Keycloak recebe só os números
    document.addEventListener('submit', () => {
        const field = document.getElementById('username');
        if (field && looksLikeCpf(field.value)) {
            field.value = field.value.replace(/\D/g, '');
        }
    }, true);
})();