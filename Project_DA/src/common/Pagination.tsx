import { getVisiblePages } from "@/utils/utils";
import { FaChevronLeft, FaChevronRight } from "react-icons/fa";

interface IPaginationProps {
    currentPage: number;
    totalPage: number;
    pageSize: number;
    onPageClick: (page: number) => void;
}
const Pagination = (props: IPaginationProps) => {
    const { currentPage, totalPage, onPageClick } = props;

    const pages = getVisiblePages(currentPage, totalPage);

    const handleChangePage = (page: number) => {
        if (page > 0 && page <= totalPage) {
            onPageClick(page);
        }
    };

    return (
        <div className="flex items-center gap-2">
            <button
                onClick={() => handleChangePage(currentPage - 1)}
                title="prev page"
                disabled={currentPage === 1}
                className=" hover:cursor-pointer px-3 py-2 rounded-lg text-sm bg-gray-100 hover:bg-gray-200 text-gray-700 disabled:opacity-50 disabled:cursor-not-allowed"
            >
                <FaChevronLeft />
            </button>

            {pages.map((page, i) => (
                <button
                    key={i}
                    disabled={page === "..."}
                    value={page}
                    onClick={() =>
                        typeof page === "number" && handleChangePage(page)
                    }
                    className={`hover:cursor-pointer px-3 py-2 rounded-lg text-sm ${
                        page === currentPage
                            ? "bg-indigo-600 text-white"
                            : "bg-gray-100 hover:bg-gray-200 text-gray-700"
                    } ${page === "..." ? "cursor-default" : ""}`}
                >
                    {page}
                </button>
            ))}

            <button
                onClick={() => handleChangePage(currentPage + 1)}
                title="next page"
                disabled={currentPage === totalPage}
                className="hover:cursor-pointer px-3 py-2 rounded-lg text-sm bg-gray-100 hover:bg-gray-200 text-gray-700 disabled:opacity-50 disabled:cursor-not-allowed"
            >
                <FaChevronRight />
            </button>
        </div>
    );
};

export default Pagination;
