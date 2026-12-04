// UniTrack shared JavaScript
document.addEventListener('DOMContentLoaded', function () {
  // Mobile sidebar toggle
  var btn = document.getElementById('menuBtn');
  var sidebar = document.getElementById('sidebar');
  if (btn && sidebar) {
    btn.addEventListener('click', function () { sidebar.classList.toggle('open'); });
  }

  // Ask before dangerous actions: <form data-confirm="Are you sure?">
  document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!window.confirm(form.getAttribute('data-confirm'))) { e.preventDefault(); }
    });
  });

  // Live table filter: <input data-filter="#tableId">
  document.querySelectorAll('input[data-filter]').forEach(function (input) {
    var table = document.querySelector(input.getAttribute('data-filter'));
    if (!table) { return; }
    input.addEventListener('input', function () {
      var term = input.value.trim().toLowerCase();
      table.querySelectorAll('tbody tr[data-row]').forEach(function (row) {
        row.style.display = row.textContent.toLowerCase().indexOf(term) === -1 ? 'none' : '';
      });
    });
  });

  // Success alerts fade away after a few seconds
  document.querySelectorAll('.alert-success').forEach(function (el) {
    setTimeout(function () { el.style.display = 'none'; }, 5000);
  });
});
