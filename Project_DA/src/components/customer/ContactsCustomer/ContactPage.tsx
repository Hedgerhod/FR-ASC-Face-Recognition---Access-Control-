import type { ICustomerContacts } from "@/types/auth.type";
import { Mail, Phone, Trash2, Users } from "lucide-react";
import { useState } from "react";
import { FaAddressBook } from "react-icons/fa";
import { MdUpdate } from "react-icons/md";
import ModelAddEditContact from "./ModelAddEditContact";
import ConfirmationModal from "@/components/common/ConfirmationModal";
import { useDispatch } from "react-redux";
import type { AppDispatch } from "@/store/store";
import {
    handleDeleteContactThunk,
    handleGetDataProfileThunk,
} from "@/pages/Auth/Auth.thunk";
import { toast } from "react-toastify";

interface IContactPageProps {
    data: ICustomerContacts[];
}
const ContactPage = ({ data }: IContactPageProps) => {
    const [showModel, setShowModel] = useState<boolean>(false);
    const [dataContact, setDataContact] = useState<ICustomerContacts | null>(
        null
    );
    const [showModelDeleteContact, setModelDeleteContact] =
        useState<boolean>(false);
    const dispatch = useDispatch<AppDispatch>();

    const handleShowModel = () => {
        setShowModel(true);
    };
    const handleHideModel = () => {
        setShowModel(false);
        setDataContact(null);
    };
    const handleDeleteContact = (contactId: ICustomerContacts) => {
        setDataContact(contactId);
        setModelDeleteContact(true);
    };
    const handleConfirmDeleteContact = async () => {
        const resultAction = await dispatch(
            handleDeleteContactThunk(dataContact?.id!)
        );
        if (handleDeleteContactThunk.fulfilled.match(resultAction)) {
            resultAction.payload.match({
                ok: async (val) => {
                    await dispatch(handleGetDataProfileThunk());
                    setDataContact(null);
                    setModelDeleteContact(false);
                    toast.success(val.message);
                },
                err: async (error) => {
                    setModelDeleteContact(false);
                    setDataContact(null);
                    toast.error(error.message);
                },
            });
        }
    };
    const handleOpenModelUpdateContact = (contact: ICustomerContacts) => {
        setDataContact(contact);
        handleShowModel();
    };
    return (
        <div className="bg-white rounded-2xl shadow-lg p-6 mt-8">
            <div className="flex items-center justify-between mb-6">
                <h4 className="text-lg font-semibold text-gray-900">
                    Additional Contacts
                </h4>

                <div className="flex items-center gap-3 ">
                    <FaAddressBook
                        className="hover:cursor-pointer"
                        title="Add Contact"
                        onClick={() => handleShowModel()}
                    />
                    <span className="text-sm text-gray-500 bg-gray-100 px-3 py-1 rounded-full">
                        {data.length} contact
                        {data.length !== 1 ? "s" : ""}
                    </span>
                </div>
            </div>

            {data.length > 0 ? (
                <div className="space-y-4">
                    {data.map((contact) => (
                        <div
                            key={contact.id}
                            className="border border-gray-200 rounded-xl p-4 hover:border-blue-300 hover:shadow-md transition-all duration-200"
                        >
                            <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4">
                                <div className="flex-1">
                                    <div className="flex items-start gap-3">
                                        <div className="flex-1 min-w-0">
                                            <div className="flex items-center gap-2 mb-1">
                                                <h5 className="font-medium text-gray-900 truncate">
                                                    {contact.contactName ||
                                                        "Unnamed Contact"}
                                                </h5>
                                                {contact.position && (
                                                    <span className="text-xs bg-blue-100 text-blue-700 px-2 py-1 rounded-md font-medium">
                                                        {contact.position}
                                                    </span>
                                                )}
                                            </div>

                                            <div className="space-y-1">
                                                <div className="flex items-center gap-2 text-sm text-gray-600">
                                                    <Mail className="w-4 h-4 text-gray-400 flex-shrink-0" />
                                                    <span className="truncate">
                                                        {contact.contactEmail}
                                                    </span>
                                                </div>

                                                <div className="flex items-center gap-2 text-sm text-gray-600">
                                                    <Phone className="w-4 h-4 text-gray-400 flex-shrink-0" />
                                                    <span>
                                                        {contact.contactPhone}
                                                    </span>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <div className="flex sm:flex-col items-center sm:items-end gap-3 sm:gap-2">
                                    <div className="flex gap-2">
                                        <button
                                            className="hover:cursor-pointer p-2 text-gray-400 hover:text-blue-600 hover:bg-green-50 rounded-lg transition-colors"
                                            title="Update"
                                            onClick={() =>
                                                handleOpenModelUpdateContact(
                                                    contact
                                                )
                                            }
                                        >
                                            <MdUpdate className="w-4 h-4" />
                                        </button>
                                        <button
                                            className="hover:cursor-pointer p-2 text-gray-400 hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                                            onClick={() =>
                                                handleDeleteContact(contact)
                                            }
                                            title="Delete"
                                        >
                                            <Trash2 className="w-4 h-4" />
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            ) : (
                <div className="text-center text-gray-500 py-12">
                    <div className="w-16 h-16 mx-auto mb-4 bg-gray-100 rounded-full flex items-center justify-center">
                        <Users className="w-8 h-8 text-gray-400" />
                    </div>
                    <p className="text-lg font-medium mb-2">
                        No additional contacts found
                    </p>
                    <p className="text-sm">
                        Contacts will appear here when they are added to this
                        customer
                    </p>
                </div>
            )}
            {showModel && (
                <ModelAddEditContact
                    dataContact={dataContact}
                    onHide={handleHideModel}
                ></ModelAddEditContact>
            )}
            <ConfirmationModal
                isOpen={showModelDeleteContact}
                onClose={() => setModelDeleteContact(false)}
                onConfirm={handleConfirmDeleteContact}
                title={`Delete Contact ?`}
                message={`Are you sure you want to delete Contact ? This action cannot be undone.`}
            />
        </div>
    );
};

export default ContactPage;
