import SectionHeaderServicePackage from "@/components/customer/SectionHeaderServicePackage";
import { Power } from "lucide-react";
import { memo } from "react";

interface IDeactivateServicePackage {
    showModel: () => void;
}
const DeactivateServicePackage = memo(
    ({ showModel }: IDeactivateServicePackage) => {
        return (
            <div className="bg-red-50 rounded-3xl shadow-lg border-2 border-red-200 p-8 transition-transform duration-300 hover:scale-[1.01] mb-8">
                <SectionHeaderServicePackage
                    icon={<Power className="w-6 h-6 text-red-600" />}
                    title="Danger Zone"
                    red
                />
                <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-6">
                    <div>
                        <p className="text-slate-700 font-medium mb-2">
                            Deactivate this package immediately
                        </p>
                        <p className="text-slate-500">
                            This action cannot be undone and will stop all
                            services.
                        </p>
                    </div>
                    <button
                        className="hover:cursor-pointer flex items-center gap-3 px-6 py-3 text-red-600 border-2 border-red-300 rounded-2xl hover:bg-red-100 transition-all duration-200 font-semibold hover:scale-105"
                        onClick={showModel}
                    >
                        <Power className="w-5 h-5" />
                        Deactivate Package
                    </button>
                </div>
            </div>
        );
    }
);

export default DeactivateServicePackage;
