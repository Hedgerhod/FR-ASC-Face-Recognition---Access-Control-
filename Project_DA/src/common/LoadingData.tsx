export interface ILoadingDataProps {
    titleLoading: string;
}
const LoadingData = ({ titleLoading }: ILoadingDataProps) => (
    <div className="flex justify-center items-center w-full h-full">
        <span className="animate-spin rounded-full h-6 w-6 border-b-2 border-gray-900 mr-2" />

        {titleLoading}
    </div>
);

export default LoadingData;
