import type { NewArrival, WarrantyAlert } from '../types';

export const SAMPLE_WARRANTY_ALERTS: WarrantyAlert[] = [
  { id: 'w1', toolName: 'DeWalt Drill 20V', daysLeft: 14 },
];

export const SAMPLE_NEW_ARRIVALS: NewArrival[] = [
  {
    id: 'n1',
    title: { en: 'New 40V XGT Series', ro: 'Noua serie 40V XGT' },
    image: 'https://www.tooled-up.com/blog/wp-content/uploads/2020/01/New-Makita-40v-XGT-Tools.jpg',
  },
  {
    id: 'n2',
    title: { en: 'POWERSTACK 5.0Ah Battery Pack', ro: 'Acumulator POWERSTACK 5.0Ah' },
    image: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRED4sy7W7PCL4RmQpOiYU9pG5DuVl0tmm4SRLFepO0LDTihECxKrInI1o&s=10',
  },
];
