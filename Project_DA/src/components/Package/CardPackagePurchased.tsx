import {
  E_STATUS_PACKAGE,
  type IDataChildrenBERegisterPackage,
  type IElementField,
} from "@/types/servicePacket";
import { CgGift } from "react-icons/cg";
import { FaCrown, FaDollarSign, FaUserSecret, FaMapPin } from "react-icons/fa";
import { GoArrowRight } from "react-icons/go";
import { HiBadgeCheck } from "react-icons/hi";
import { LiaCalendarDaySolid } from "react-icons/lia";
import { useNavigate } from "react-router";

export interface ICardPackagePurchasedProps {
  packageDetail: IDataChildrenBERegisterPackage;
}

const CardPackagePurchased = ({
  packageDetail,
}: ICardPackagePurchasedProps) => {
  const navigate = useNavigate();

  const elementField: IElementField[] = [
    {
      icon: <FaCrown className="w-4 h-4" />,
      label: "Type",
      value: packageDetail.packageName,
      isShow: true,
    },
    {
      icon: <HiBadgeCheck className="w-4 h-4" />,
      label: "Area",
      value: packageDetail.area,
      isShow: true,
    },
    {
      icon: <FaUserSecret className="w-4 h-4" />,
      label: "Max Users",
      value: packageDetail.maxUsers,
      isShow: true,
    },
    {
      icon: <LiaCalendarDaySolid className="w-4 h-4" />,
      label: "Duration",
      value: (
        <span className="flex items-center gap-1">
          {packageDetail.startDate}
          <GoArrowRight className="text-gray-400" />
          {packageDetail.endDate}
        </span>
      ),
      isShow: false,
    },
    {
      icon: <FaDollarSign className="w-4 h-4" />,
      label: "Fee",
      value: `${packageDetail.fee.toLocaleString()} VND`,
      isShow: false,
    },
    {
      icon: <CgGift className="w-4 h-4" />,
      label: "Discount",
      value: packageDetail.discountCodeName || "None",
      isShow: false,
    },
  ];

  const isPremium = packageDetail.packageName.includes("Premium");
  const isExpired = packageDetail.status === "EXPIRED";

  const handleNavigate = (
    customerPackageId: number,
    areaName: string,
    locationName: string
  ): void => {
    navigate(`serviceDetail/${customerPackageId}`, {
      state: { areaName, locationName },
    });
  };
  return (
    <div
      className={`hover:cursor-pointer relative border rounded-xl shadow-sm p-5 transition-all duration-300 hover:shadow-md ${
        isPremium
          ? "border-yellow-200 bg-gradient-to-br from-yellow-50 to-yellow-100 hover:border-yellow-300"
          : "border-gray-200 bg-white hover:border-indigo-200"
      } ${isExpired ? "opacity-80 grayscale-[30%]" : ""}`}
      onClick={() =>
        handleNavigate(
          packageDetail.id,
          packageDetail.area,
          packageDetail.locationName
        )
      }
    >
      <div className="flex justify-between items-start mb-4">
        <div>
          <h3
            className={`text-lg font-bold mb-1 flex items-center gap-2 ${
              isPremium ? "text-yellow-700" : "text-gray-800"
            }`}
          >
            <FaMapPin
              className={`w-4 h-4 ${
                isPremium ? "text-yellow-500" : "text-gray-500"
              }`}
            />
            {packageDetail.locationName}
          </h3>
        </div>
        <span
          className={`text-xs font-semibold px-2.5 py-1 rounded-full ${
            packageDetail.status === E_STATUS_PACKAGE.Active
              ? isPremium
                ? "bg-yellow-100 text-yellow-800 border-yellow-300"
                : "bg-emerald-100 text-emerald-800 border-emerald-300"
              : "bg-gray-300 text-white "
          }`}
        >
          {packageDetail.status}
        </span>
      </div>

      <ul className="space-y-3 text-sm text-gray-700 mb-4">
        {elementField.map((item, index) => (
          <li
            key={index}
            className={`${!item.isShow ? "hidden" : "flex items-start gap-3"} `}
          >
            <span
              className={`mt-0.5 ${
                isPremium ? "text-yellow-500" : "text-indigo-500"
              }`}
            >
              {item.icon}
            </span>
            <div className="flex-1">
              <span className="text-gray-500">{item.label}:</span>{" "}
              <span
                className={`${
                  isPremium ? "font-medium text-yellow-800" : "text-gray-800"
                }`}
              >
                {item.value}
              </span>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
};

export default CardPackagePurchased;
