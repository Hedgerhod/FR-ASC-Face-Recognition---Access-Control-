import type { IOption } from "@/common/SelectField";
import SelectMuilti from "@/common/SelectMuilti";
import type { IControlPointRule } from "@/pages/CustomerPage/ManagerEmployee/ModelAddEditEmployee";
import { IoMdInformationCircleOutline } from "react-icons/io";

interface IRuleControlPointProps {
    controlPointRule: IControlPointRule;
    handleSelectRule: (controlPointId: number, value: IOption[]) => void;
}
const RuleControlPoint = ({
    controlPointRule,
    handleSelectRule,
}: IRuleControlPointProps) => {
    const ruleOption: IOption[] = controlPointRule.ruleIds.map((rule) => {
        return {
            label: rule.ruleType,
            value: String(rule.id),
        };
    });
    return (
        <div
            key={controlPointRule.controlPointId}
            className="relative p-6 rounded-2xl bg-gradient-to-br from-white to-gray-50 border border-gray-100 shadow-sm hover:shadow-md transition-all duration-300 group"
        >
            <div className="absolute top-0 left-0 w-1.5 h-full bg-indigo-500 rounded-l-2xl"></div>
            <div className="absolute top-4 right-4 w-3 h-3 rounded-full bg-indigo-100 opacity-0 group-hover:opacity-100 transition-opacity"></div>

            <div className="flex items-start space-x-4">
                <div className="flex-1 min-w-0">
                    <h3 className="text-xl font-semibold text-gray-800 mb-3 flex items-center">
                        <IoMdInformationCircleOutline />
                        <span className="ml-1">Pick Rules : </span>
                        <span className="ml-2 px-2 py-1 text-xs font-medium bg-indigo-100 text-indigo-800 rounded-full">
                            {controlPointRule.controlPointLabel}
                        </span>
                    </h3>

                    <SelectMuilti
                        isMulti
                        placeholder="Select Rules"
                        options={ruleOption}
                        valueProps={controlPointRule.selectedRuleId ?? []}
                        onChangeSelect={(selected) =>
                            handleSelectRule(
                                controlPointRule.controlPointId,
                                Array.isArray(selected) ? [...selected] : []
                            )
                        }
                        classNameProps="block w-full px-4 py-3 text-base border-gray-200 rounded-xl focus:ring-2 focus:ring-indigo-200 focus:border-indigo-500 shadow-sm"
                    />
                </div>
            </div>
        </div>
    );
};

export default RuleControlPoint;
