import { components, type MultiValueGenericProps } from "react-select";
import { FiSettings } from "react-icons/fi";
import type { IOption } from "./SelectField";

const CustomMultiValueLabel = (props: MultiValueGenericProps<IOption>) => {
  const handleOpenRuleConfig = (e: React.MouseEvent) => {
    e.stopPropagation();
    const selectedOption = props.data;
    // Configuration logic for the selected option can be added here
  };

  return (
    <components.MultiValueLabel {...props}>
      <div className="flex items-center gap-1">
        <span>{props.data.label}</span>
        <FiSettings
          size={14}
          className="cursor-pointer hover:text-blue-500"
          onClick={handleOpenRuleConfig}
        />
      </div>
    </components.MultiValueLabel>
  );
};

export default CustomMultiValueLabel;
