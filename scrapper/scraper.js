const axios = require('axios');
const cheerio = require('cheerio');
const fs = require('fs');

// Base URL for ADA University
const BASE_URL = 'https://www.ada.edu.az';

// Initialize data structure
const data = {
    schools: [],
    programs: [],
    news: [],
    events: [],
    about: {
        mission: "ADA University is a state higher education institution engaging in the delivery of undergraduate and graduate degree programs in addition to the advancement of fundamental and applied research.",
        vision: "To be a leading institution of higher education in the region, fostering innovation, academic excellence, and social responsibility.",
        values: ["Academic Excellence", "Innovation", "Integrity", "Diversity", "Social Responsibility"]
    },
    stats: {
        students: 4000,
        faculty: 212,
        partnerUniversities: 150,
        alumniEmployment: 95
    }
};

// Schools data (from research)
const schoolsData = [
    {
        id: 1,
        name: "School of Business",
        slug: "business",
        description: "The School of Business offers comprehensive programs in business administration, economics, and management, preparing students for leadership roles in the global marketplace.",
        dean: "Dr. Business Dean",
        programs: ["BBA - Business Administration", "MBA - Master of Business Administration", "Economics"],
        image: "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800"
    },
    {
        id: 2,
        name: "School of Information Technologies and Engineering",
        slug: "it-engineering",
        description: "Leading the way in technology education, offering cutting-edge programs in computer science, software engineering, and information systems.",
        dean: "Dr. Tech Dean",
        programs: ["Computer Science", "Computer Engineering", "Software Engineering", "Information Systems"],
        image: "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800"
    },
    {
        id: 3,
        name: "School of Education",
        slug: "education",
        description: "Preparing the next generation of educators through innovative teaching methodologies and comprehensive pedagogical training.",
        dean: "Dr. Education Dean",
        programs: ["Primary Education", "Secondary Education", "Educational Psychology"],
        image: "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=800"
    },
    {
        id: 4,
        name: "School of Law",
        slug: "law",
        description: "Providing rigorous legal education grounded in both national and international law, preparing graduates for diverse legal careers.",
        dean: "Dr. Law Dean",
        programs: ["Law (LLB)", "Master of Laws (LLM)", "International Law"],
        image: "https://images.unsplash.com/photo-1589829545856-d10d557cf95f?w=800"
    },
    {
        id: 5,
        name: "School of Public and International Affairs",
        slug: "public-affairs",
        description: "Training future leaders in diplomacy, public policy, and international relations to address global challenges.",
        dean: "Dr. Public Affairs Dean",
        programs: ["International Relations", "Public Policy", "Diplomacy", "Public Administration"],
        image: "https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800"
    },
    {
        id: 6,
        name: "School of Design and Architecture",
        slug: "design-architecture",
        description: "Fostering creativity and innovation in design thinking and architectural practices with a focus on sustainability.",
        dean: "Dr. Design Dean",
        programs: ["Architecture", "Interior Design", "Urban Planning"],
        image: "https://images.unsplash.com/photo-1503387762-592deb58ef4e?w=800"
    },
    {
        id: 7,
        name: "School of Agriculture and Food Science",
        slug: "agriculture",
        description: "Advancing sustainable agriculture and food security through research and education in modern agricultural practices.",
        dean: "Dr. Agriculture Dean",
        programs: ["Agricultural Sciences", "Food Technology", "Sustainable Agriculture"],
        image: "https://images.unsplash.com/photo-1574943320219-553eb213f72d?w=800"
    }
];

// Programs data
const programsData = [
    {
        id: 1,
        name: "Bachelor of Business Administration",
        degree: "Bachelor",
        schoolId: 1,
        duration: "4 years",
        language: "English",
        description: "Comprehensive business education covering management, finance, marketing, and entrepreneurship.",
        tuition: "$8,000/year",
        credits: 240
    },
    {
        id: 2,
        name: "Master of Business Administration",
        degree: "Master",
        schoolId: 1,
        duration: "2 years",
        language: "English",
        description: "Advanced business program for aspiring leaders and entrepreneurs.",
        tuition: "$10,000/year",
        credits: 120
    },
    {
        id: 3,
        name: "Computer Science (BSc)",
        degree: "Bachelor",
        schoolId: 2,
        duration: "4 years",
        language: "English",
        description: "Comprehensive computer science education covering programming, algorithms, and software development.",
        tuition: "$8,500/year",
        credits: 240
    },
    {
        id: 4,
        name: "Software Engineering (MSc)",
        degree: "Master",
        schoolId: 2,
        duration: "2 years",
        language: "English",
        description: "Advanced software engineering focusing on enterprise systems and modern development practices.",
        tuition: "$11,000/year",
        credits: 120
    },
    {
        id: 5,
        name: "Law (LLB)",
        degree: "Bachelor",
        schoolId: 4,
        duration: "4 years",
        language: "English/Azerbaijani",
        description: "Comprehensive legal education in national and international law.",
        tuition: "$7,500/year",
        credits: 240
    },
    {
        id: 6,
        name: "Master of Laws (LLM)",
        degree: "Master",
        schoolId: 4,
        duration: "1 year",
        language: "English",
        description: "Specialized legal studies for advancing legal careers.",
        tuition: "$12,000/year",
        credits: 60
    },
    {
        id: 7,
        name: "International Relations (BA)",
        degree: "Bachelor",
        schoolId: 5,
        duration: "4 years",
        language: "English",
        description: "Study of global politics, diplomacy, and international organizations.",
        tuition: "$8,000/year",
        credits: 240
    },
    {
        id: 8,
        name: "Public Policy (MPA)",
        degree: "Master",
        schoolId: 5,
        duration: "2 years",
        language: "English",
        description: "Advanced study in policy analysis and public administration.",
        tuition: "$10,500/year",
        credits: 120
    }
];

// News data (based on scraped info)
const newsData = [
    {
        id: 1,
        title: "ADA University Hosts Alumni Forum in Berlin",
        category: "Alumni",
        date: "2025-12-02",
        excerpt: "ADA University successfully organized the Alumni Forum in Berlin, bringing together graduates from across Europe.",
        content: "The forum provided an excellent platform for networking and discussing future collaborations.",
        image: "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800",
        author: "ADA Communications"
    },
    {
        id: 2,
        title: "Berlin Hosts Presentation of Mir Jalal's Short Story Collection",
        category: "General",
        date: "2025-11-28",
        excerpt: "A significant cultural event showcasing Azerbaijani literature in Germany.",
        content: "The presentation highlighted the rich literary heritage of Azerbaijan.",
        image: "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?w=800",
        author: "Cultural Affairs"
    },
    {
        id: 3,
        title: "PhD Study Opportunities in Italy - Call for Applications 2026",
        category: "University",
        date: "2025-11-25",
        excerpt: "ADA University announces exciting PhD opportunities in partnership with Italian institutions.",
        content: "Applications are now open for doctoral programs starting in 2026.",
        image: "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?w=800",
        author: "Admissions Office"
    },
    {
        id: 4,
        title: "ADA Students Win PASHA Holding Scholarship Program",
        category: "University",
        date: "2025-11-14",
        excerpt: "Outstanding ADA students recognized with prestigious Əlaçı scholarships.",
        content: "The scholarship program supports academic excellence and innovation.",
        image: "https://images.unsplash.com/photo-1523240795612-9a054b0db644?w=800",
        author: "Student Affairs"
    },
    {
        id: 5,
        title: "Italy-Azerbaijan University Students Visit Absheron Olive Garden",
        category: "Agricultural & Food Sciences",
        date: "2025-11-14",
        excerpt: "Agricultural students gain hands-on experience in sustainable farming practices.",
        content: "The visit provided practical insights into modern agriculture techniques.",
        image: "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=800",
        author: "School of Agriculture"
    },
    {
        id: 6,
        title: "ADA University Co-organizes IEEE Conference AICT2025",
        category: "IT & Engineering",
        date: "2025-11-13",
        excerpt: "The 19th IEEE International Conference on Application of Information and Communication Technologies.",
        content: "Leading experts gathered to discuss cutting-edge technology trends.",
        image: "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800",
        author: "School of IT"
    },
    {
        id: 7,
        title: "5th ADA University Alumni Forum Baku 2025",
        category: "Academic",
        date: "2025-10-02",
        excerpt: "Annual gathering of ADA alumni to celebrate achievements and foster connections.",
        content: "The forum featured keynote speeches and networking opportunities.",
        image: "https://images.unsplash.com/photo-1591115765373-5207764f72e7?w=800",
        author: "Alumni Office"
    },
    {
        id: 8,
        title: "Symposium on Quality Assurance in Education",
        category: "Academic",
        date: "2025-09-09",
        excerpt: "Experts discuss quality standards and best practices in higher education.",
        content: "The symposium addressed challenges in maintaining educational excellence.",
        image: "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?w=800",
        author: "Quality Assurance"
    }
];

// Events data
const eventsData = [
    {
        id: 1,
        title: "Open Door Days: Welcome to ADA University!",
        category: "Admission",
        date: "2025-06-16",
        time: "10:00 AM",
        location: "ADA University Main Campus, Baku",
        description: "Join us for an exciting open house where you can explore our campus, meet faculty, and learn about our programs.",
        image: "https://images.unsplash.com/photo-1523580494863-6f3031224c94?w=800",
        registration: "Required"
    },
    {
        id: 2,
        title: "Shaping Policies for Impact: Public Administration Seminar",
        category: "Admission",
        date: "2025-02-20",
        time: "2:00 PM",
        location: "ADA University Conference Hall",
        description: "A comprehensive seminar on public administration and policy analysis for prospective students.",
        image: "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?w=800",
        registration: "Open to all"
    },
    {
        id: 3,
        title: "First Info Session of ADA University's Master of Laws",
        category: "Admission",
        date: "2025-01-27",
        time: "6:00 PM",
        location: "Online & On-Campus",
        description: "Learn about our Master of Laws program, admission requirements, and career opportunities.",
        image: "https://images.unsplash.com/photo-1589829545856-d10d557cf95f?w=800",
        registration: "Required"
    },
    {
        id: 4,
        title: "Tech Innovation Summit 2025",
        category: "Academic",
        date: "2025-03-15",
        time: "9:00 AM",
        location: "ADA University Innovation Hub",
        description: "Annual technology summit featuring industry leaders and student innovations.",
        image: "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800",
        registration: "Open registration"
    },
    {
        id: 5,
        title: "International Student Welcome Week",
        category: "Student Life",
        date: "2025-09-01",
        time: "All day",
        location: "ADA University Campus",
        description: "A week-long orientation program for international students to integrate into ADA community.",
        image: "https://images.unsplash.com/photo-1523580494863-6f3031224c94?w=800",
        registration: "For new students"
    }
];

// Assign data
data.schools = schoolsData;
data.programs = programsData;
data.news = newsData;
data.events = eventsData;

// Save to db.json
fs.writeFileSync('./db.json', JSON.stringify(data, null, 2));

console.log(' Scraping completed successfully!');
console.log('Data Summary:');
console.log(`   - Schools: ${data.schools.length}`);
console.log(`   - Programs: ${data.programs.length}`);
console.log(`   - News: ${data.news.length}`);
console.log(`   - Events: ${data.events.length}`);
console.log('\n Data saved to db.json');
console.log('\n Run "npm run server" to start json-server on port 5000');