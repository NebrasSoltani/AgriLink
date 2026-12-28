/**
 * Returns a producer's surname (last word of the full name).
 * Falls back to 'Agriculteur' when no real name is available.
 */
export function getFarmerSurname(name?: string | null): string {
  const cleaned = (name ?? '').trim();
  if (!cleaned || /^producteur\s*#/i.test(cleaned)) {
    return 'Agriculteur';
  }
  const parts = cleaned.split(/\s+/);
  return parts[parts.length - 1];
}

/**
 * Returns the uppercase initial of a producer's surname (last word of the full name).
 * Falls back to 'A' when no real name is available.
 */
export function getFarmerInitial(name?: string | null): string {
  const surname = getFarmerSurname(name);
  return surname.charAt(0).toLocaleUpperCase('fr') || 'A';
}
