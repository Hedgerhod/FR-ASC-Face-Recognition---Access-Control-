import {
    sieunhando,
    sieunhanhong,
    sieunhantim,
    sieunhanvang,
    sieunhanxanh,
} from "@/assets/images";
export interface IItemLandingPage {
    title: string;
    description: string;
    action: string;
}

export interface ITeamMembers {
    name: string;
    role: string;
    srcImg: string;
    description: string;
}
export interface IProductComparison {
    feature: string;
    fr: string | boolean;
    report: string | boolean;
    manage: string | boolean;
}
export const items: IItemLandingPage[] = [
    {
        title: "Optimally protecting workers' personal information.",
        description: "We comply with all data security regulations.",
        action: "Learn more",
    },
    {
        title: "Keep your biometric data safe.",
        description: "Our solutions meet the highest standards of security.",
        action: "Sign up",
    },
    {
        title: "Leading biometric data security solutions.",
        description: "We are committed to protecting workers' privacy.",
        action: "Contact",
    },
];

export const teamMembers: ITeamMembers[] = [
    {
        name: "Lương Quốc Tuấn",
        role: "FrontEnd Developer",
        srcImg: sieunhando,
        description:
            "Skilled in building responsive and modern user interfaces using React and Tailwind CSS.",
    },
    {
        name: "Nguyễn Lê Đại Sơn",
        role: "BackEnd Developer",
        srcImg: sieunhanxanh,
        description:
            "Experienced in designing scalable APIs and managing databases with Java SpringBoot.",
    },
    {
        name: "Ánh Nguyệt",
        role: "Tester",
        srcImg: sieunhanhong,
        description:
            "Expert in manual and automated testing to ensure product quality and reliability.",
    },
    {
        name: "Phạm Gia Bảo",
        role: "BackEnd Developer",
        srcImg: sieunhantim,
        description:
            "Focuses on server-side development, system architecture, and performance optimization.",
    },
    {
        name: "Lâm Việt Anh",
        role: "BackEnd Developer",
        srcImg: sieunhanvang,
        description:
            "Specialized in RESTful API development, database management, and security practices.",
    },
];

export const productComparison: IProductComparison[] = [
    {
        feature: "Access Control",
        fr: "Unlimited",
        report: "25",
        manage: "10",
    },
    {
        feature: "Time Tracking",
        fr: true,
        report: true,
        manage: true,
    },
    {
        feature: "Human Resources Management",
        fr: true,
        report: true,
        manage: true,
    },
    {
        feature: "Easy to Deploy",
        fr: true,
        report: true,
        manage: false,
    },
    {
        feature: "Data Security",
        fr: true,
        report: false,
        manage: false,
    },
];
