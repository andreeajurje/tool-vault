import type { Tool } from '../types';

export const SAMPLE_TOOLS: Tool[] = [
  // ================= DEWALT TOOLS =================
  {
    id: 'dewalt-dcd796b',
    brand: 'DeWalt',
    name: '20V MAX XR 1/2" Hammer Drill/Driver',
    code: 'DCD796B',
    category: 'category.drills',
    batteryPlatform: '20V MAX',
    image: 'https://images.thdstatic.com/productImages/4d79fc5d-22ba-4030-9cd9-6910f9c80c6b/svn/dewalt-hammer-drills-dcd796b-64_600.jpg',
    warrantyMonths: 36,
    manualUrl: 'https://www.dewalt.com/support/documentation',
    description: 'Compact and lightweight brushless hammer drill delivering up to 57% more run time over brushed.',
    compatibleAccessories: [
      { id: 'acc-dcb205', name: '20V MAX 5.0Ah Battery', code: 'DCB205' },
      { id: 'acc-dcb115', name: '20V MAX Charger', code: 'DCB115' },
      { id: 'acc-dwa2t40ir', name: '40-Piece FlexTorq Bit Set', code: 'DWA2T40IR' }
    ]
  },
  {
    id: 'dewalt-dcf887b',
    brand: 'DeWalt',
    name: '20V MAX XR 1/4" 3-Speed Impact Driver',
    code: 'DCF887B',
    category: 'category.drills',
    batteryPlatform: '20V MAX',
    image: 'https://cdn11.bigcommerce.com/s-7dbrlj0ox8/images/stencil/1280x1280/products/52619/123296/DCF887B__84114.1738947809.jpg?c=1',
    warrantyMonths: 36,
    manualUrl: 'https://www.dewalt.com/support/documentation',
    description: 'Delivers 1,825 in-lbs of max torque with 3-speed settings for versatility.',
    compatibleAccessories: [
      { id: 'acc-dcb205', name: '20V MAX 5.0Ah Battery', code: 'DCB205' },
      { id: 'acc-dwa2t40ir', name: '40-Piece FlexTorq Bit Set', code: 'DWA2T40IR' }
    ]
  },
  {
    id: 'dewalt-dcs570b',
    brand: 'DeWalt',
    name: '20V MAX XR 7-1/4" Circular Saw',
    code: 'DCS570B',
    category: 'category.saws',
    batteryPlatform: '20V MAX',
    image: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRLMqJHPjr5zzakRKbVLlsb_8c6kTqjTUUXyzn-7bA3HpB0O-oql-I2nR0&s=10',
    warrantyMonths: 36,
    manualUrl: 'https://www.dewalt.com/support/documentation',
    description: 'Delivers the power and depth of cut of a corded circular saw with 5200 RPM.',
    compatibleAccessories: [
      { id: 'acc-dwa171424', name: '7-1/4" 24T Framing Saw Blade', code: 'DWA171424' },
      { id: 'acc-dcb606', name: '60V/20V FLEXVOLT 6.0Ah Battery', code: 'DCB606' }
    ]
  },
  {
    id: 'dewalt-dcg405b',
    brand: 'DeWalt',
    name: '20V MAX XR 4-1/2" Angle Grinder',
    code: 'DCG405B',
    category: 'category.grinders',
    batteryPlatform: '20V MAX',
    image: 'https://cdn11.bigcommerce.com/s-339jtbkolv/images/stencil/1280x1280/products/9756/31030/dewalt-dewalt-20v-max-xr-4.5-in-slide-switch-small-angle-grinder-with-kickback-brake-tool-only-dcg405b__33568.1700506899.jpg?c=1',
    warrantyMonths: 36,
    manualUrl: 'https://www.dewalt.com/support/documentation',
    description: 'Features kickback brake and E-CLUTCH system to protect the user.',
    compatibleAccessories: [
      { id: 'acc-dwa8062', name: '4-1/2" Cutting Wheel 10-Pack', code: 'DWA8062' },
      { id: 'acc-dcb205', name: '20V MAX 5.0Ah Battery', code: 'DCB205' }
    ]
  },
  {
    id: 'dewalt-dcs356b',
    brand: 'DeWalt',
    name: '20V MAX XR Oscillating Multi-Tool',
    code: 'DCS356B',
    category: 'category.rotary',
    batteryPlatform: '20V MAX',
    image: 'https://cdn4.volusion.store/qlkkc-stjmf/v/vspfiles/photos/DCS356B-2.jpg?v-cache=1765462382',
    warrantyMonths: 36,
    manualUrl: 'https://www.dewalt.com/support/documentation',
    description: '3-speed selector allows users to choose their speed setting based on application.',
    compatibleAccessories: [
      { id: 'acc-dwa4216', name: '5-Piece Oscillating Blade Kit', code: 'DWA4216' }
    ]
  },

  // ================= MAKITA TOOLS =================
  {
    id: 'makita-xph14z',
    brand: 'Makita',
    name: '18V LXT Brushless 1/2" Hammer Drill/Driver',
    code: 'XPH14Z',
    category: 'category.drills',
    batteryPlatform: '18V LXT',
    image: 'https://m.media-amazon.com/images/I/51HsVx83dLL._AC_UL450_SY450_QL70_.jpg',
    warrantyMonths: 36,
    manualUrl: 'https://www.makitatools.com/service/manuals',
    description: 'Delivers 1,250 in-lbs. of Max Torque; ideal for drilling in masonry, wood, and metal.',
    compatibleAccessories: [
      { id: 'acc-bl1850b', name: '18V LXT 5.0Ah Battery', code: 'BL1850B' },
      { id: 'acc-dc18rc', name: 'Rapid Optimum Charger', code: 'DC18RC' }
    ]
  },
  {
    id: 'makita-xdt16z',
    brand: 'Makita',
    name: '18V LXT Brushless Quick-Shift 4-Speed Impact Driver',
    code: 'XDT16Z',
    category: 'category.drills',
    batteryPlatform: '18V LXT',
    image: 'https://i.ebayimg.com/images/g/LGQAAOSw7ypeRc8J/s-l400.jpg',
    warrantyMonths: 36,
    manualUrl: 'https://www.makitatools.com/service/manuals',
    description: 'Features Quick-Shift Mode, Assist Mode, and 1,600 in-lbs of Max Torque.',
    compatibleAccessories: [
      { id: 'acc-bl1850b', name: '18V LXT 5.0Ah Battery', code: 'BL1850B' },
      { id: 'acc-a-98348', name: 'ImpactX 50-Piece Driver Bit Set', code: 'A-98348' }
    ]
  },
  {
    id: 'makita-xsh06z',
    brand: 'Makita',
    name: '18V X2 (36V) LXT 7-1/4" Circular Saw',
    code: 'XSH06Z',
    category: 'category.saws',
    batteryPlatform: '18V LXT',
    image: 'https://m.media-amazon.com/images/I/61iol5ovCoL._AC_UF894,1000_QL80_.jpg',
    warrantyMonths: 36,
    manualUrl: 'https://www.makitatools.com/service/manuals',
    description: 'Powered by two 18V LXT batteries for 36V power and performance without leaving the 18V platform.',
    compatibleAccessories: [
      { id: 'acc-b-61656', name: '7-1/4" 24T Carbide-Tipped Blade', code: 'B-61656' },
      { id: 'acc-bl1850b2', name: '18V LXT 5.0Ah Battery 2-Pack', code: 'BL1850B-2' }
    ]
  },
  {
    id: 'makita-xag04z',
    brand: 'Makita',
    name: '18V LXT Brushless 4-1/2" / 5" Cut-Off/Angle Grinder',
    code: 'XAG04Z',
    category: 'category.grinders',
    batteryPlatform: '18V LXT',
    image: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRbOe43HuIO9E2OJJQogx4eamU5bjXEcj-HxMsw-lDccg&s=10',
    warrantyMonths: 36,
    manualUrl: 'https://www.makitatools.com/service/manuals',
    description: 'Automatic Speed Change technology adjusts speed and torque during operation for optimum performance.',
    compatibleAccessories: [
      { id: 'acc-a-95956', name: '4-1/2" Cut-Off Wheels 5-Pack', code: 'A-95956' },
      { id: 'acc-bl1850b', name: '18V LXT 5.0Ah Battery', code: 'BL1850B' }
    ]
  },
  {
    id: 'makita-hr2470',
    brand: 'Makita',
    name: '1" SDS-PLUS Rotary Hammer (3-Mode)',
    code: 'HR2470',
    category: 'category.rotary',
    batteryPlatform: 'platform.corded',
    image: 'https://cdn.dedeman.ro/media/catalog/product/1/0/1087548_1_1.jpg?optimize=low&fit=bounds&height=700&width=700&canvas=700:700',
    warrantyMonths: 12,
    manualUrl: 'https://www.makitatools.com/service/manuals',
    description: 'Powerful 7.0 AMP motor delivers 2.1 J (1.55 ft.lbs.) of impact energy to handle demanding jobs.',
    compatibleAccessories: [
      { id: 'acc-d-00790', name: 'SDS-Plus Carbide Bit Set 5-Pc', code: 'D-00790' }
    ]
  }
];
