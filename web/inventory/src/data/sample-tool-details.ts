import type { ToolDetails } from '../types';

export const SAMPLE_TOOL_DETAILS: ToolDetails = {
  purchaseDate: '2024-03-15',
  serialNumber: 'DW-9834211-X',
  assignedTeam: { en: 'Team Bravo (Electrical)', ro: 'Echipa Bravo (instalații electrice)' },
  currentJobSite: { en: 'Metro Tower - Floor 4', ro: 'Metro Tower - etajul 4' },
  lastUsedHoursAgo: 2,
  status: 'inUse',
  history: [
    {
      id: 'h1',
      date: '2026-09-12',
      title: { en: 'Checked out to Metro Tower', ro: 'Trimisă pe șantier la Metro Tower' },
      subtitle: {
        en: 'Assigned to Team Bravo (Mike Johnson)',
        ro: 'Dată în primire echipei Bravo (Mike Johnson)',
      },
      type: 'checkout',
    },
    {
      id: 'h2',
      date: '2026-05-10',
      title: { en: 'Annual Maintenance Service', ro: 'Revizie anuală' },
      subtitle: {
        en: 'Cleaned, brushes inspected, motor calibrated',
        ro: 'Curățată, perii colectoare verificate, motor calibrat',
      },
      type: 'service',
    },
    {
      id: 'h3',
      date: '2024-03-16',
      title: { en: 'Warranty Registered', ro: 'Garanție înregistrată' },
      subtitle: {
        en: 'Registered online at manufacturer portal',
        ro: 'Înregistrată online pe site-ul producătorului',
      },
      type: 'warranty',
    },
    {
      id: 'h4',
      date: '2024-03-15',
      title: { en: 'Purchased', ro: 'Cumpărată' },
      subtitle: {
        en: 'Acquired from authorized dealer',
        ro: 'De la un distribuitor autorizat',
      },
      type: 'purchase',
    },
  ],
};
