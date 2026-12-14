/* Small helpers for the Electricity Bill Calculator. All billing maths is done in Java on the server. */
(function () {
    'use strict';

    // ----- Mobile menu -----
    var toggle = document.querySelector('[data-nav-toggle]');
    var links = document.getElementById('nav-links');
    if (toggle && links) {
        toggle.addEventListener('click', function () {
            var open = links.classList.toggle('open');
            toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
        });
    }

    // ----- Calculator page only -----
    var form = document.getElementById('bill-form');
    if (!form) { return; }

    var previous = document.getElementById('previousReading');
    var current = document.getElementById('currentReading');
    var unitsLabel = document.getElementById('units-live');

    function toNumber(text) {
        var value = (text || '').trim();
        return /^-?\d+$/.test(value) ? parseInt(value, 10) : null;
    }

    // Live hint only. The server (Java) repeats every check.
    function updateUnits() {
        var p = toNumber(previous.value);
        var c = toNumber(current.value);
        unitsLabel.className = 'units-live';
        if (p === null || c === null) { unitsLabel.textContent = ''; return; }
        if (p < 0 || c < 0) {
            unitsLabel.textContent = 'Meter readings cannot be negative.';
            unitsLabel.classList.add('warn');
        } else if (c < p) {
            unitsLabel.textContent = 'Current reading is lower than the previous reading.';
            unitsLabel.classList.add('warn');
        } else {
            unitsLabel.textContent = 'Units consumed: ' + (c - p);
        }
    }
    previous.addEventListener('input', updateUnits);
    current.addEventListener('input', updateUnits);
    updateUnits();

    // ----- Reset button: clear every field -----
    var resetButton = document.querySelector('[data-reset]');
    if (resetButton) {
        resetButton.addEventListener('click', function () {
            Array.prototype.forEach.call(form.querySelectorAll('input[type="text"]'), function (input) {
                input.value = '';
            });
            var firstChoice = form.querySelector('input[type="radio"]');
            if (firstChoice) { firstChoice.checked = true; }
            var alertBox = document.querySelector('.alert');
            if (alertBox) { alertBox.parentNode.removeChild(alertBox); }
            updateUnits();
            document.getElementById('consumerName').focus();
        });
    }

    // ----- Print only the bill (print stylesheet hides everything else) -----
    var printButton = document.querySelector('[data-print]');
    if (printButton) {
        printButton.addEventListener('click', function () { window.print(); });
    }

    // On phones, jump to the result after calculating.
    var bill = document.getElementById('bill');
    if (bill && window.innerWidth < 900) {
        bill.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
}());
