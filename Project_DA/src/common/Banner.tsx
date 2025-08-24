import { motion } from "framer-motion";
interface IBannerProps {
    title?: string;
    detail?: string;
    classProps?: string;
}
const Banner = (props: IBannerProps) => {
    return (
        <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
            className={`border p-6 rounded-xl text-center shadow mb-6 w-full ${props.classProps}`}
        >
            <p className="text-lg font-semibold mb-1">{props.title}</p>
            <p className="text-sm">{props.detail}</p>
        </motion.div>
    );
};

export default Banner;
