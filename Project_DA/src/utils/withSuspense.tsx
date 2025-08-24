import Loading from "@/common/Loading";
import  { Suspense, type ComponentType } from "react";

const withSuspense = (Children: ComponentType) => {
    return (
        <Suspense fallback={<Loading></Loading>}>
            <Children />
        </Suspense>
    );
};

export default withSuspense;
