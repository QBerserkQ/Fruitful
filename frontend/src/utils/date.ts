// Local date as YYYY-MM-DD (NOT toISOString, which is UTC)
export function toLocalDateString(d: Date = new Date()): string {
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

export function toLocalMonthString(d: Date = new Date()): string {
    return toLocalDateString(d).slice(0, 7);
}