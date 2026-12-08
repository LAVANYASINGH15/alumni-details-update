// Client-side checks mirror the server rules so people get instant feedback.
// The server still re-validates everything.

export const PHONE_RE = /^\+?[0-9]{10,13}$/;
const THIS_YEAR = new Date().getFullYear();

export function validateContact(contactNumber) {
  const errors = {};
  const value = (contactNumber || '').trim();
  if (!value) errors.contactNumber = 'Contact number is required';
  else if (!PHONE_RE.test(value)) errors.contactNumber = 'Enter 10 to 13 digits, optionally starting with +';
  return errors;
}

export function validateEducation(f) {
  const errors = {};
  if (!f.degree.trim()) errors.degree = 'Degree is required';
  if (!f.collegeName.trim()) errors.collegeName = 'College name is required';
  const joining = Number(f.joiningYear);
  const passing = Number(f.passingYear);
  if (!f.joiningYear) errors.joiningYear = 'Joining year is required';
  else if (!Number.isInteger(joining) || joining < 1950 || joining > 2100) errors.joiningYear = 'Enter a valid year (1950 or later)';
  if (!f.passingYear) errors.passingYear = 'Passing year is required';
  else if (!Number.isInteger(passing) || passing < 1950 || passing > 2100) errors.passingYear = 'Enter a valid year (1950 or later)';
  else if (!errors.joiningYear && passing < joining) errors.passingYear = 'Passing year cannot be before the joining year';
  else if (passing > THIS_YEAR) errors.passingYear = 'Passing year cannot be in the future';
  return errors;
}

export function validateWork(f) {
  const errors = {};
  const today = new Date().toISOString().slice(0, 10);
  if (!f.organisationId) errors.organisationId = 'Select an organisation';
  if (!f.position.trim()) errors.position = 'Position is required';
  if (!f.joiningDate) errors.joiningDate = 'Joining date is required';
  else if (f.joiningDate > today) errors.joiningDate = 'Joining date cannot be in the future';
  if (!f.current) {
    if (!f.leavingDate) errors.leavingDate = 'Enter the leaving date, or tick "I currently work here"';
    else if (f.leavingDate > today) errors.leavingDate = 'Leaving date cannot be in the future';
    else if (f.joiningDate && f.leavingDate < f.joiningDate) errors.leavingDate = 'Leaving date cannot be before the joining date';
  }
  return errors;
}

export function validateAlumniCreate(f) {
  const errors = {};
  if (!f.rollNumber.trim()) errors.rollNumber = 'Roll number is required';
  if (!f.firstName.trim()) errors.firstName = 'First name is required';
  if (!f.email.trim()) errors.email = 'Email is required';
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(f.email.trim())) errors.email = 'Enter a valid email address';
  if (f.contactNumber.trim() && !PHONE_RE.test(f.contactNumber.trim())) errors.contactNumber = 'Enter 10 to 13 digits, optionally starting with +';
  return errors;
}

export function validateOrganisation(f) {
  const errors = {};
  if (!f.name.trim()) errors.name = 'Organisation name is required';
  return errors;
}

export function formatDate(iso) {
  if (!iso) return '';
  const [y, m, d] = iso.split('-').map(Number);
  return new Date(y, m - 1, d).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' });
}
